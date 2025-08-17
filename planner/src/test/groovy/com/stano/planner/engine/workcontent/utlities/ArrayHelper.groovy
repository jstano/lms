package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength

public class ArrayHelper {

   def createDistributionItemArray(dateTimeRange, periodLength) {
      def distributionItemListCreator = new DistributionItemListCreator();
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      return array1
   }

   def populateTestArray(workMinutes, int startingIndex, List<DistributionItem> emptyList) {

      int valueCounter = 0;
      for (int counter = 0; counter < emptyList.size(); counter++) {
         if ((counter >= startingIndex) && (valueCounter < workMinutes.size())) {
            DistributionItem item = emptyList.get(counter);
            item.addToPeriodValue(workMinutes[valueCounter++]);
         }
      }
   }
}
