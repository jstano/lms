package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.Cloner;
import com.stano.planner.util.TimeValuePair;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DistributionItemListCreator {

   private static final int MINUTES_PER_DAY = DateTimeConstants.MINUTES_PER_DAY;
   private static final int ARRAY_LENGTH_IN_DAYS = 2;

   public List<DistributionItem> createArray(GeneratorParameters generatorParameters) {

      LocalDateTime startDateTime = generatorParameters.getShiftDate().atStartOfDay();
      LocalDateTime endDateTime = generatorParameters.getShiftDate().plusDays(ARRAY_LENGTH_IN_DAYS).atStartOfDay();
      DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(startDateTime,
                                                                                                     endDateTime,
                                                                                                     generatorParameters.getPlannerSettings()
                                                                                                                        .getPeriodLength());

      return createArray(dateTimeRangeWithPeriodLength);

   }


   public List<DistributionItem> cloneAndResetArray(List<DistributionItem> originalList) {

      List<DistributionItem> cloned = new Cloner().deepClone(originalList);

      for (DistributionItem item : cloned) {
         item.setValuePerPeriod(0.0);
      }

      return cloned;
   }

   public List<DistributionItem> createArray(DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      List<DistributionItem> distributionArray = new ArrayList<DistributionItem>();

      if (dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes() > 0) {
         int periodCount = (MINUTES_PER_DAY * ARRAY_LENGTH_IN_DAYS) / dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes();


         LocalDateTime startPeriodTime = dateTimeRangeWithPeriodLength.getDateTimeRange().getStartDateTime();

         LocalDateTime currentPeriodDateTime = LocalDateTime.of(startPeriodTime.getYear(),
                                                                 startPeriodTime.getMonthValue(),
                                                                 startPeriodTime.getDayOfMonth(),
                                                                 0,
                                                                 0);

         for (int periodIndex = 0; periodIndex < periodCount; periodIndex++) {
            distributionArray.add(new DistributionItem(periodIndex, currentPeriodDateTime, 0));
            // increment for next pass thru
            currentPeriodDateTime = currentPeriodDateTime.plusMinutes(dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes());
         }
      }

      return distributionArray;
   }

   public List<TimeValuePair> convert(List<DistributionItem> distributionItems) {

      List<TimeValuePair> timeValuePairs = new ArrayList<TimeValuePair>(distributionItems.size());

      for (DistributionItem distributionItem : distributionItems) {
         timeValuePairs.add(distributionItem.toTimeValuePair());
      }

      return timeValuePairs;
   }
}
