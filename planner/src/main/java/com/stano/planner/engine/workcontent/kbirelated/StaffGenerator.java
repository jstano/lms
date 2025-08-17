package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.NonFlowedDistributionMethod;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.ShiftRelatedStandardValue;
import com.stano.planner.engine.entities.WorkContentLogDetail;
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.calculator.CalculateWorkMinutesPerUnit;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.Distributor;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorFactory;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardValueFilter;
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardsFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class StaffGenerator {

   @Autowired private ShiftRelatedStandardsFilter shiftRelatedStandardsFilter;
   @Autowired private ShiftRelatedStandardValueFilter shiftRelatedStandardValueFilter;
   @Autowired private CalculateWorkMinutesPerUnit calculateWorkMinutesPerUnit;
   @Autowired private DistributorFactory distributorFactory;

   public List<List<DistributionItem>> handleStaffWork(GeneratorParameters generatorParameters, int numberOfShifts, KbiRelatedResults kbiRelatedResults) {

      PlannerModel plannerModel = generatorParameters.getPlannerModel();

      List<List<DistributionItem>> results = new ArrayList<List<DistributionItem>>();

      Map<NonFlowedDistributionMethod, List<ShiftRelatedStandard>> nonFlowedStandardsMap = shiftRelatedStandardsFilter.filterStandardsForStaff(generatorParameters).stream()
                                                                                                                      .collect(Collectors.groupingBy(ShiftRelatedStandard::getNonFlowedDistributionMethod));;

      for (Map.Entry<NonFlowedDistributionMethod, List<ShiftRelatedStandard>> entry : nonFlowedStandardsMap.entrySet() ) {
         int workTotal = calculateTotalWorkMinutes(entry.getValue(), generatorParameters, kbiRelatedResults);

         Distributor distributor = distributorFactory.getNonFlowedDistributor(entry.getKey());

         List<DistributionItem> distributed = distributor.distribute(workTotal * numberOfShifts, generatorParameters);
         plannerModel.addDistributionListToCurrentWorkLogDetail(distributed, WorkContentLogDetailArrayType.MINUTES);
         results.add(distributed);
      }
      return results;
   }

   private int calculateTotalWorkMinutes(List<ShiftRelatedStandard> shiftRelatedStandards,
                                         GeneratorParameters generatorParameters,
                                         KbiRelatedResults kbiRelatedResults) {

      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      PlannerSettings plannerSettings = generatorParameters.getPlannerSettings();
      LocalDate shiftDate = generatorParameters.getShiftDate();
      int workTotalMinutes = 0;

      for (ShiftRelatedStandard shiftRelatedStandard : shiftRelatedStandards) {
         int kbiValue = plannerModel.getKbiValue(shiftRelatedStandard.getKbi(), shiftDate);
         int suppressValue = shiftRelatedStandard.getSuppressValue();
         ShiftRelatedStandardValue shiftRelatedStandardValue = shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue,
                                                                                                                            plannerModel,
                                                                                                                            shiftDate,
                                                                                                                            shiftRelatedStandard);
         WorkContentLogDetail workContentLogDetail = kbiRelatedResults.getWorkContentLogger().createNewWorkContentLogDetail(shiftRelatedStandard);
         workContentLogDetail.setKbiValue(kbiValue);
         workContentLogDetail.setSuppressValue(suppressValue);

         if (shiftRelatedStandardValue != null) {
            workContentLogDetail.setFromVolume(shiftRelatedStandardValue.getShiftRelatedRange().getFromVolume());
            workContentLogDetail.setToVolume(shiftRelatedStandardValue.getShiftRelatedRange().getToVolume());
            workContentLogDetail.setStandardValue(shiftRelatedStandardValue.getValue());

            double shiftLength = Math.min(plannerSettings.getMaxShift(), generatorParameters.getAssignmentShiftDetail().getShiftLength());
            int suppressedKbiValue = Math.max((kbiValue - suppressValue), 0);
            workTotalMinutes += calculateWorkMinutesPerUnit.calculate(shiftRelatedStandard.getUnits(),
                                                                      shiftRelatedStandardValue.getValue(),
                                                                      suppressedKbiValue,
                                                                      shiftLength,
                                                                      workContentLogDetail);
         }
      }
      return workTotalMinutes;
   }
}
