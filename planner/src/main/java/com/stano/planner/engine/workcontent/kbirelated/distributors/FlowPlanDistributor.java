package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.FlowPatternDataProvider;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.integerrange.IntegerRange;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlowPlanDistributor implements Distributor {

   @Autowired private DistributionItemListCreator distributionItemListCreator;
   @Autowired private FlowPatternDataProvider flowPatternDataProvider;
   @Autowired private FlowPlanRetentionDistributor flowPlanRetentionDistributor;
   @Autowired private FlowPlanCapacityDistributor flowPlanCapacityDistributor;

   private static final double PERCENTAGE_CONVERSION = 100.0;

   @Override
   public List<DistributionItem> distribute(double workInMinutes,
                                            ShiftRelatedStandard shiftRelatedStandard,
                                            GeneratorParameters generatorParameters) {

      List<DistributionItem> distributionResultList = distributionItemListCreator.createArray(generatorParameters);
      List<DistributionItem> flowPatternPeriods = flowPatternDataProvider.getFlowPatternData(generatorParameters, shiftRelatedStandard);

      if (flowPatternPeriods == null) {
         return distributionResultList;
      }

      generatorParameters.getPlannerModel()
                         .addDistributionListToCurrentWorkLogDetail(flowPatternPeriods, WorkContentLogDetailArrayType.FLOW_PERCENTS);

      DateTimeRangeWithPeriodLength shiftDateRange = generatorParameters.getShiftDateRange();
      KBI kbi = shiftRelatedStandard.getKbi();

      if (!shiftRelatedStandard.isIgnoreRetention()) {
         flowPatternPeriods = flowPlanRetentionDistributor.applyRetentionToList(flowPatternPeriods,
                                                                                generatorParameters.getPlannerModel(),
                                                                                kbi,
                                                                                shiftDateRange.getPeriodLengthInMinutes());
      }

      distributeWork(workInMinutes,
                     generatorParameters.getPlannerModel(),
                     shiftDateRange,
                     distributionResultList,
                     flowPatternPeriods);

      return flowPlanCapacityDistributor.applyCapacityToList(distributionResultList,
                                                             generatorParameters.getPlannerModel(),
                                                             kbi,
                                                             workInMinutes,
                                                             shiftDateRange);
   }

   private void distributeWork(double workInMinutes,
                               PlannerModel plannerModel,
                               DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                               List<DistributionItem> distributionResultList,
                               List<DistributionItem> flowPatternPeriods) {

      IntegerRange indexRange = dateTimeRangeWithPeriodLength.getIndexRange();

      for (int index = indexRange.getStart(); index <= indexRange.getEnd(); index++) {
         int flowPatternIndex = index;

         if (index >= flowPatternPeriods.size()) {
            flowPatternIndex = 0;
         }

         double flowPatternPercentage = Numbers.roundPercent(flowPatternPeriods.get(flowPatternIndex).getValuePerPeriod() / PERCENTAGE_CONVERSION);

         DistributionItem item = distributionResultList.get(index);
         item.addToPeriodValue(roundFractionalMinutes(plannerModel, workInMinutes * flowPatternPercentage));
      }
   }

   private double roundFractionalMinutes(PlannerModel plannerModel, double minutes) {

      if (plannerModel.isLegacyFlowPatternRounding()) {
         return roundUp(minutes);
      }
      else {
         return Numbers.roundRawHours(minutes);
      }
   }

   private int roundUp(double value) {

      if ((value - (int)value) >= 0.5) {
         return (int)value + 1;
      }

      return (int)value;
   }
}
