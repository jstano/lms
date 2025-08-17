package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;

import java.util.List;

public class LowestCommonDenominatorConverter implements FlowPatternToDistributionConverter {

   private FlowPattern flowPattern;
   private int periodLengthInMinutes;


   public LowestCommonDenominatorConverter(FlowPattern flowPattern, DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      this.flowPattern = flowPattern;
      this.periodLengthInMinutes = dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes();
   }

   public List<DistributionItem> getConvertedFlowPatternList(List<DistributionItem> convertListToPopulate, int flowPatternSizeInMinutes) {

      int lcd = calculateLeastCommonDenominator(periodLengthInMinutes, flowPatternSizeInMinutes);
      int flowExponent = findDenominator(flowPatternSizeInMinutes, lcd);
      int distoExponent = findDenominator(periodLengthInMinutes, lcd);


      int itemCounter = 0;
      int distributionIndex = 0;

      while (itemCounter < flowPattern.getFlowPatternPeriod().size()) {
         double flowPeriodValues = 0.0;

         for (int aa = 0; aa < flowExponent; aa++) {
            flowPeriodValues += flowPattern.getFlowPatternPeriod().get(itemCounter++).getPatternValue();
         }

         double dividedAmount = Numbers.roundPercent(flowPeriodValues / distoExponent);
         double remainder = 0.0;
         for (int bb = 0; bb < distoExponent; bb++) {
            convertListToPopulate.get(distributionIndex++).addToPeriodValue(dividedAmount);
            remainder += dividedAmount;
         }
         if (remainder < flowPeriodValues) {
            convertListToPopulate.get(distributionIndex - 1).addToPeriodValue(flowPeriodValues - remainder);
         }
      }

      return convertListToPopulate;
   }


   private int calculateLeastCommonDenominator(int timePeriod1, int timePeriod2) {

      if (timePeriod1 <= 0 || timePeriod2 <= 0) {
         throw new IllegalArgumentException("Cannot compute the least  common multiple of two numbers if one, at least, is negative.");
      }

      int max, min;
      if (timePeriod1 > timePeriod2) {
         max = timePeriod1;
         min = timePeriod2;
      }
      else {
         max = timePeriod2;
         min = timePeriod1;
      }
      for (int i = 1; i <= min; i++) {
         if ((max * i) % min == 0) {
            return i * max;
         }
      }
      throw new IllegalStateException("Cannot find the least common multiple of numbers " + timePeriod1 + " and " + timePeriod2);
   }


   private int findDenominator(int timePeriod, int lcd) {

      return lcd / timePeriod;
   }

}
