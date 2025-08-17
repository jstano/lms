package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.CloneServices;

import java.util.List;

public class MinimumValuesAdjuster {

   private CloneServices cloneServices = new CloneServices();

   /**
    * Iterate over the list and compare the calculated bodies-per-period to the minimum value.  If the minimum value is greater, use that.
    *
    * @param bodiesPerPeriod list of calculated bodies per period
    * @param minList         list of user defined minimum number of bodies allowed per period
    * @return list of bodies per period that are not fewer than defined
    */
   List<DistributionItem> applyMinimumValuesToBodies(List<DistributionItem> bodiesPerPeriod,
                                                     List<DistributionItem> minList,
                                                     GeneratorParameters generatorParameters) {

      List<DistributionItem> minDistributionList = cloneServices.deepClone(bodiesPerPeriod);

      if (hasWork(bodiesPerPeriod, generatorParameters)) {
         for (int counter : generatorParameters.getShiftDateRange().getIndexRange()) {
            int bodiesItemValue = (int)bodiesPerPeriod.get(counter).getValuePerPeriod();
            int minItemValue = (int)minList.get(counter).getValuePerPeriod();

            minDistributionList.get(counter).setValuePerPeriod(bodiesItemValue < minItemValue ? minItemValue : bodiesItemValue);
         }
      }

      return minDistributionList;
   }

   private boolean hasWork(List<DistributionItem> bodiesPerPeriod, GeneratorParameters generatorParameters) {
      for (int counter : generatorParameters.getShiftDateRange().getIndexRange()) {
         if (bodiesPerPeriod.get(counter).getValuePerPeriod() != 0) {
            return true;
         }
      }

      return false;
   }
}
