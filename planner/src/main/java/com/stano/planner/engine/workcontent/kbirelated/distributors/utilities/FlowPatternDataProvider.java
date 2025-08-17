package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.entities.FlowPlan;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class FlowPatternDataProvider {

   private final FlowPlanProvider flowPlanProvider;
   private final FlowPatternToDistributionFactory flowPatternToDistributionFactory;
   private final FlowPatternsProvider flowPatternsProvider;

   @Autowired
   public FlowPatternDataProvider(FlowPlanProvider flowPlanProvider,
                                  FlowPatternToDistributionFactory flowPatternToDistributionFactory,
                                  FlowPatternsProvider flowPatternsProvider) {

      this.flowPlanProvider = flowPlanProvider;
      this.flowPatternToDistributionFactory = flowPatternToDistributionFactory;
      this.flowPatternsProvider = flowPatternsProvider;
   }

   public List<DistributionItem> getFlowPatternData(GeneratorParameters generatorParameters, ShiftRelatedStandard shiftRelatedStandard) {

      FlowPlan flowPlan = flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard);

      if (flowPlan == null) {
         return null;
      }

      FlowPatterns flowPatterns = flowPatternsProvider.getFlowPatterns(generatorParameters.getPlannerModel(),
                                                                       flowPlan,
                                                                       shiftRelatedStandard.getKbi(),
                                                                       generatorParameters.getShiftDate());

      if (!flowPatterns.getFlowPattern().isPresent()) {
         return null;
      }

      if (flowPatterns.getFlowPatternIdUsedForActualData() != null) {
         generatorParameters.getPlannerModel().getCurrentWorkLogDetail().setFlowPatternActualDataUsed(true);
         generatorParameters.getPlannerModel()
                            .getCurrentWorkLogDetail()
                            .setFlowPatternIdUsedForActualData(flowPatterns.getFlowPatternIdUsedForActualData());
      } else {
         generatorParameters.getPlannerModel().getCurrentWorkLogDetail().setFlowPatternActualDataUsed(false);
         generatorParameters.getPlannerModel().getCurrentWorkLogDetail().setFlowPattern(flowPatterns.getFlowPattern().get());
      }

      return createFlowPatternData(generatorParameters, flowPatterns);
   }

   private List<DistributionItem> createFlowPatternData(GeneratorParameters generatorParameters, FlowPatterns flowPatterns) {

      FlowPattern flowPattern = flowPatterns.getFlowPattern().get();
      DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength = generatorParameters.getShiftDateRange();
      int minutesPerPeriod = dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes();
      int periodsPerDay = DateTimeConstants.MINUTES_PER_DAY / minutesPerPeriod;

      List<DistributionItem> flowPatternStartDayPeriods = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern,
                                                                                                                                    dateTimeRangeWithPeriodLength);

      List<DistributionItem> flowPatternData = new ArrayList<>();

      IntStream.range(0, periodsPerDay).forEach(index -> {
         flowPatternData.add(flowPatternStartDayPeriods.get(index));
      });

      LocalDateTime dateTime = generatorParameters.getShiftDate().plusDays(1).atStartOfDay();

      if (flowPatterns.getNextDayFlowPattern().isPresent()) {
         List<DistributionItem> flowPatternNextDayPeriods = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(
            flowPatterns.getNextDayFlowPattern().get(),
            dateTimeRangeWithPeriodLength);

         for (int index = 0; index < periodsPerDay; index++) {
            DistributionItem distributionItem = flowPatternNextDayPeriods.get(index);

            flowPatternData.add(new DistributionItem(distributionItem.getPeriod() + periodsPerDay,
                                                     dateTime,
                                                     distributionItem.getValuePerPeriod()));

            dateTime = dateTime.plusMinutes(minutesPerPeriod);
         }
      }
      else {
         for (int index = 0; index < flowPatternStartDayPeriods.size(); index++) {
            flowPatternData.add(new DistributionItem(index + periodsPerDay,
                                                     dateTime,
                                                     0.0));

            dateTime = dateTime.plusMinutes(minutesPerPeriod);
         }
      }

      return flowPatternData;
   }
}
