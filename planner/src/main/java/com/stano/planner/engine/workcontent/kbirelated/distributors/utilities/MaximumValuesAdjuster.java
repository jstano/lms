package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.CloneServices;
import com.unifocus.framework.integerrange.IntegerRange;

import java.util.List;

public class MaximumValuesAdjuster {

   private CloneServices cloneServices = new CloneServices();

   public List<DistributionItem> applyMaximumValuesToBodies(List<DistributionItem> bodies,
                                                            List<DistributionItem> maxStaff,
                                                            GeneratorParameters generatorParameters) {

      List<DistributionItem> maxDistributionList = cloneServices.deepClone(bodies);
      IntegerRange shiftIndexRange = generatorParameters.getShiftDateRange().getIndexRange();
      boolean delayOverflow = !generatorParameters.getPlannerSettings().getTruncateMaxCoverage();

      int remainder = applyMax(shiftIndexRange,
                               maxDistributionList,
                               bodies,
                               maxStaff,
                               delayOverflow);

      if (delayOverflow && remainder > 0) {// && maxStaff.get(shiftIndexRange.getEnd() + 1).getValuePerPeriod() > 0.0) {
         IntegerRange remainderRange = IntegerRange.of(shiftIndexRange.getEnd() + 1, bodies.size() - 1);

         bodies.get(remainderRange.getStart()).setValuePerPeriod(remainder);

         distributeOverflow(remainderRange, maxDistributionList, maxStaff, remainder);
      }

      return maxDistributionList;
   }

   private int applyMax(IntegerRange shiftIndexRange,
                        List<DistributionItem> maxDistributionList,
                        List<DistributionItem> bodies,
                        List<DistributionItem> maxStaff,
                        boolean delayOverflow) {

      int remainder = 0;

      for (int index : shiftIndexRange) {
         int bodiesForPeriod = (int)bodies.get(index).getValuePerPeriod();
         int maxBodiesForPeriod = (int)maxStaff.get(index).getValuePerPeriod();
         int maxBodiesWithRemainder = bodiesForPeriod + remainder;

         if (maxBodiesForPeriod == 0) {
            maxDistributionList.get(index).setValuePerPeriod(maxBodiesWithRemainder);
            remainder = 0;
         }
         else if (maxBodiesWithRemainder > maxBodiesForPeriod) {
            maxDistributionList.get(index).setValuePerPeriod(maxBodiesForPeriod);

            if (delayOverflow) {
               remainder = maxBodiesWithRemainder - maxBodiesForPeriod;
            }
         }
         else {
            maxDistributionList.get(index).setValuePerPeriod(maxBodiesWithRemainder);
            remainder = 0;
         }
      }

      return remainder;
   }

   private void distributeOverflow(IntegerRange shiftIndexRange,
                                   List<DistributionItem> maxDistributionList,
                                   List<DistributionItem> maxStaff,
                                   int overflowBodies) {

      int remainder = overflowBodies;

      for (int index : shiftIndexRange) {

         int maxBodiesForPeriod = (int)maxStaff.get(index).getValuePerPeriod();
         if (maxBodiesForPeriod == 0) {
            break;
         }

         if (remainder > maxBodiesForPeriod) {
            maxDistributionList.get(index).setValuePerPeriod(maxBodiesForPeriod);
            remainder = remainder - maxBodiesForPeriod;
         }
         else {
            maxDistributionList.get(index).setValuePerPeriod(remainder);
            remainder = 0;
         }
      }
   }
}
