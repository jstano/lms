package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;

import java.util.List;

public class SmallerFlowPlanToLargerDistributionConverter implements FlowPatternToDistributionConverter {

   private FlowPattern flowPattern;
   private int periodLengthInMinutes;


   public SmallerFlowPlanToLargerDistributionConverter(FlowPattern flowPattern, DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      this.flowPattern = flowPattern;
      this.periodLengthInMinutes = dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes();
   }

   public List<DistributionItem> getConvertedFlowPatternList(List<DistributionItem> convertListToPopulate, int flowPatternSizeInMinutes) {

      int periodCounter = periodLengthInMinutes / flowPatternSizeInMinutes;
      int distributionIndex = 0;
      int itemCounter = 0;
      while (itemCounter < flowPattern.getFlowPatternPeriod().size()) {
         // iterate over the distribution list by hour and accumulate
         double flowPeriodValues = 0.0;
         for (int aa = 0; aa < periodCounter; aa++) {
            flowPeriodValues += flowPattern.getFlowPatternPeriod().get(itemCounter++).getPatternValue();
         }
         convertListToPopulate.get(distributionIndex++).addToPeriodValue(flowPeriodValues);
      }
      return convertListToPopulate;
   }
}
