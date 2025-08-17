package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.WorkContent;
import com.stano.planner.engine.entities.WorkContentLogArrayType;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionMinutesToBodiesConverter;
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.MinMaxAdjuster;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class KbiRelatedStandardsProcessorForShift {

   @Autowired private NonStaffRelatedStandardsProcessor nonStaffRelatedStandardsProcessor;
   @Autowired private DistributionMinutesToBodiesConverter distributionMinutesToBodiesConverter;
   @Autowired private MinMaxAdjuster minMaxAdjuster;
   @Autowired private StaffStandardsProcessor staffStandardsProcessor;
   @Autowired private WorkContentRecordCreator workContentRecordCreator;
   @Autowired private PlannedShiftRecordCreator plannedShiftRecordCreator;
   @Autowired private DistributionAggregator distributionAggregator;
   @Autowired private BreakCalculator breakCalculator;

   public void processStandardsForShift(GeneratorParameters generatorParameters) {

      KbiRelatedResults kbiRelatedResults = generatorParameters.getPlannerModel().getKbiRelatedResults();
      generatorParameters.getPlannerModel().createNewWorkContentLog(generatorParameters);

      NonStaffResults nonStaffResults = processNonStaffStandards(generatorParameters);

      List<DistributionItem> staffWorkMinutesPerPeriod = processStaffStandards(generatorParameters,
                                                                                       nonStaffResults,
                                                                                       kbiRelatedResults);

      List<DistributionItem> bodiesFinalPerPeriod = calculateFinalBodies(generatorParameters,
                                                                         nonStaffResults.getNonStaffWorkMinutesPerPeriod(),
                                                                         staffWorkMinutesPerPeriod);

      kbiRelatedResults.getWorkContents().addAll(generateWorkContentRecords(generatorParameters, bodiesFinalPerPeriod));

      kbiRelatedResults.getPlannedShifts().addAll(generatePlannedShifts(generatorParameters, bodiesFinalPerPeriod));
   }


   private NonStaffResults processNonStaffStandards(GeneratorParameters generatorParameters) {

      List<List<DistributionItem>> nonStaffWork = nonStaffRelatedStandardsProcessor.processNonStaffRelatedStandards(generatorParameters);

      List<DistributionItem> nonStaffWorkMinutesPerPeriod = distributionAggregator.aggregate(generatorParameters, nonStaffWork);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(nonStaffWorkMinutesPerPeriod,
                                                                                     WorkContentLogArrayType.NS_TOTAL_NO_BREAK);

      List<DistributionItem> nonStaffBreaksPerPeriod = breakCalculator.handleBreaks(generatorParameters, nonStaffWorkMinutesPerPeriod);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(nonStaffBreaksPerPeriod, WorkContentLogArrayType.NS_BREAK);

      List<DistributionItem> nonStaffTotalMinutesPerPeriod = distributionAggregator.aggregate(generatorParameters,
                                                                                              nonStaffWorkMinutesPerPeriod,
                                                                                              nonStaffBreaksPerPeriod);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(nonStaffTotalMinutesPerPeriod,
                                                                                     WorkContentLogArrayType.NS_TOTAL_W_BREAK);

      List<DistributionItem> bodiesPerPeriod = convertMinutesPerPeriodToBodiesPerPeriod(generatorParameters,
                                                                                        nonStaffTotalMinutesPerPeriod);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(bodiesPerPeriod, WorkContentLogArrayType.NS_BODIES);

      return new NonStaffResults(nonStaffWorkMinutesPerPeriod,
                                 adjustBodiesPerPeriodToAccountForMinMaxStaffing(generatorParameters, bodiesPerPeriod,
                                                                                 Arrays.asList(WorkContentLogArrayType.NS_MIN,
                                                                                               WorkContentLogArrayType.NS_MAX)));
   }


   private List<DistributionItem> processStaffStandards(GeneratorParameters generatorParameters,
                                                        NonStaffResults nonStaffResults,
                                                        KbiRelatedResults kbiRelatedResults) {

      List<List<DistributionItem>> staffWork = staffStandardsProcessor.processStaffRelatedStandards(generatorParameters,
                                                                                                    nonStaffResults.getNonStaffBodiesAfterBreaksApplied(),
                                                                                                    kbiRelatedResults);
      List<DistributionItem> staffMinutesPerPeriod = distributionAggregator.aggregate(generatorParameters, staffWork);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(staffMinutesPerPeriod,
                                                                                     WorkContentLogArrayType.STAFF_TOTAL_NO_BREAK);
      return staffMinutesPerPeriod;
   }

   private List<DistributionItem> calculateFinalBodies(GeneratorParameters generatorParameters,
                                                       List<DistributionItem> nonStaffWorkMinutesPerPeriod,
                                                       List<DistributionItem> staffWorkMinutesPerPeriod) {

      List<DistributionItem> nonStaffAndStaffWorkMinutesPerPeriod = distributionAggregator.aggregate(generatorParameters,
                                                                                                     nonStaffWorkMinutesPerPeriod,
                                                                                                     staffWorkMinutesPerPeriod);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(nonStaffAndStaffWorkMinutesPerPeriod,
                                                                                     WorkContentLogArrayType.NS_S_TOTAL_NO_BREAK);

      List<DistributionItem> nonStaffAndStaffBreaksPerPeriod = breakCalculator.handleBreaks(generatorParameters,
                                                                                            nonStaffAndStaffWorkMinutesPerPeriod);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(nonStaffAndStaffBreaksPerPeriod,
                                                                                     WorkContentLogArrayType.NS_S_BREAK);

      List<DistributionItem> totalWorkWithBreaksMinutesPerPeriod = distributionAggregator.aggregate(generatorParameters,
                                                                                                   nonStaffAndStaffWorkMinutesPerPeriod,
                                                                                                   nonStaffAndStaffBreaksPerPeriod);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(totalWorkWithBreaksMinutesPerPeriod,
                                                                                     WorkContentLogArrayType.NS_S_TOTAL_W_BREAKS);

      List<DistributionItem> initialBodiesPerPeriod = convertMinutesPerPeriodToBodiesPerPeriod(generatorParameters, totalWorkWithBreaksMinutesPerPeriod);
      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(initialBodiesPerPeriod, WorkContentLogArrayType.BODIES_INITIAL);

      List<DistributionItem> bodiesTotal = adjustBodiesPerPeriodToAccountForMinMaxStaffing(generatorParameters,
                                                                                                                 initialBodiesPerPeriod,
                                                                                                                 Arrays.asList(WorkContentLogArrayType.BODIES_MIN,
                                                                                                                               WorkContentLogArrayType.BODIES_MAX));

      generatorParameters.getPlannerModel()
                         .addDistributionItemArrayToCurrentWorkLog(bodiesTotal, WorkContentLogArrayType.BODIES_FINAL);
      return bodiesTotal;
   }


   private List<DistributionItem> convertMinutesPerPeriodToBodiesPerPeriod(GeneratorParameters generatorParameters,
                                                                           List<DistributionItem> minutesPerPeriod) {

      return distributionMinutesToBodiesConverter.convert(generatorParameters, minutesPerPeriod);
   }


   private List<DistributionItem> adjustBodiesPerPeriodToAccountForMinMaxStaffing(GeneratorParameters generatorParameters,
                                                                                  List<DistributionItem> bodiesPerPeriod,
                                                                                  List<WorkContentLogArrayType> arrayTypes) {

      return minMaxAdjuster.applyMinMaxValuesToList(bodiesPerPeriod, generatorParameters, arrayTypes);
   }


   private List<WorkContent> generateWorkContentRecords(GeneratorParameters generatorParameters, List<DistributionItem> bodiesPerPeriod) {

      return workContentRecordCreator.create(bodiesPerPeriod, generatorParameters);
   }

   private List<PlannedShift> generatePlannedShifts(GeneratorParameters generatorParameters, List<DistributionItem> bodiesPerPeriod) {

      return plannedShiftRecordCreator.createOrMatchExisting(bodiesPerPeriod, generatorParameters);
   }
}
