package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.SpreadStandardValue;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpreadValuesToDistributionConverter {

   @Autowired private DistributionItemListCreator distributionItemListCreator;

   private static final int MINUTES_30 = 30;
   private static final int MINUTES_15 = 15;
   private static final int MINUTES_10 = 10;
   private static final int MINUTES_30_DIVISOR = 6;
   private static final int MINUTES_15_DIVISOR = 3;
   private static final int MINUTES_10_DIVISOR = 2;

   public List<DistributionItem> convertSpreadValuesToDistributionItemList(SpreadStandardValue spreadStandardValue,
                                                                           DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {


      List<DistributionItem> distributionItemList = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength);

      switch (dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes()) {
         case MINUTES_30:
            return populateDistributionListWithMinutesPerPeriod(spreadStandardValue, distributionItemList, MINUTES_30_DIVISOR, MINUTES_30);

         case MINUTES_15:
            return populateDistributionListWithMinutesPerPeriod(spreadStandardValue, distributionItemList, MINUTES_15_DIVISOR, MINUTES_15);

         case MINUTES_10:
            return populateDistributionListWithMinutesPerPeriod(spreadStandardValue, distributionItemList, MINUTES_10_DIVISOR, MINUTES_10);
      }

      return distributionItemList;
   }

   private List<DistributionItem> populateDistributionListWithMinutesPerPeriod(SpreadStandardValue spreadStandardValue,
                                                                               List<DistributionItem> distributionItemList,
                                                                               int incrementor,
                                                                               int periodLength) {

      List<Integer> values = spreadStandardValue.getSpreadValues();
      int spreadSize = values.size();
      int distributionCounter = 0;

      for (int spreadCounter = 0; spreadCounter < spreadSize; spreadCounter += incrementor) {
         Integer spreadValue = values.get(spreadCounter);
         if (spreadValue != null) {
            distributionItemList.get(distributionCounter).addToPeriodValue(spreadValue * periodLength);
         }
         distributionCounter++;
      }

      return distributionItemList;

   }


}
