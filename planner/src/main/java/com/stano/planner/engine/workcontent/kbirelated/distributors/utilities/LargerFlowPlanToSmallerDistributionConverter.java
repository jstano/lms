package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;

import java.util.List;

public class LargerFlowPlanToSmallerDistributionConverter implements FlowPatternToDistributionConverter {

   private FlowPattern flowPattern;
   private int periodLengthInMinutes;


   public LargerFlowPlanToSmallerDistributionConverter(FlowPattern flowPattern, DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      this.flowPattern = flowPattern;
      this.periodLengthInMinutes = dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes();
   }

   public List<DistributionItem> getConvertedFlowPatternList(List<DistributionItem> convertListToPopulate, int flowPatternSizeInMinutes) {

      int periodCounter = flowPatternSizeInMinutes / periodLengthInMinutes;
      int distributionIndex = 0;
      for (int itemCounter = 0; itemCounter < flowPattern.getFlowPatternPeriod().size(); itemCounter++) {

         double flowPatternPeriod = flowPattern.getFlowPatternPeriod().get(itemCounter).getPatternValue();
         double dividedAmount = Numbers.roundPercent(flowPatternPeriod / periodCounter);
         double remainder = 0.0;
         for (int aa = 0; aa < periodCounter; aa++) {
            convertListToPopulate.get(distributionIndex++).addToPeriodValue(dividedAmount);
            remainder += dividedAmount;
         }
         if (remainder < flowPatternPeriod) {
            convertListToPopulate.get(distributionIndex - 1).addToPeriodValue(flowPatternPeriod - remainder);
         }
      }

      return convertListToPopulate;
   }
}
