package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.ShareWithSchedule;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.main.loader.sharewith.ShareWithScheduleStructure;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRange;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * ShareWith means there is a job that can be "shared with" another worker.  So if you have a cook scheduled for 8 share with hours, and there is a
 * manager who is scheduled for that time, and has four available hours, four hours can be decremented from the cooks hours.  This distributor will
 * be invoked after distributing the work minutes for a job.  If there any shareWithSchedules defined that match up with the shift, we decrement the
 * minutes and return that array for aggregation.
 */
@Component
public class ShareWithDistributor implements Distributor {

   @Autowired
   private DistributionItemListCreator distributionItemListCreator;

   @Override
   public List<DistributionItem> distribute(double workInMinutes, ShiftRelatedStandard shiftRelatedStandard, GeneratorParameters generatorParameters) {

      ShareWithScheduleStructure shareWithScheduleStructure = generatorParameters.getPlannerModel().getShareWithScheduleStructure();

      DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength = generatorParameters.getShiftDateRange();
      List<DistributionItem> distributionArray = distributionItemListCreator.createArray(generatorParameters);
      int startingIndex = dateTimeRangeWithPeriodLength.getStartIndex();
      int currentIndex = startingIndex;
      int endingIndex = dateTimeRangeWithPeriodLength.getEndIndex() - 1;

      while (workInMinutes > 0 && currentIndex < distributionArray.size()) {
         DistributionItem item = distributionArray.get(currentIndex++);
         ShareWithSchedule shareWithSchedule = shareWithScheduleStructure.findFirstMatching(generatorParameters.getAssignment().getJob(),
                                                                                            generatorParameters.getAssignment(),
                                                                                            dateTimeRangeWithPeriodLength.getDateTimeRange(),
                                                                                            item.getDateTime());

         if (shareWithSchedule == null) {
            continue;
         }

         DateTimeRange scheduleRange = createScheduleRange(generatorParameters.getShiftDate(), shareWithSchedule);

         double minutesPerPeriod = (workInMinutes > dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes()) ? dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes() : workInMinutes;

         if (scheduleRange.containsDateTimeExclusiveOfEndDateTime(item.getDateTime())) {
            item.addToPeriodValue(-1 * Numbers.roundRawHours(minutesPerPeriod));
            workInMinutes -= minutesPerPeriod;
         }

         if (currentIndex > endingIndex) {
            currentIndex = startingIndex;
         }
      }

      return distributionArray;
   }

   private DateTimeRange createScheduleRange(LocalDate shiftDate, ShareWithSchedule shareWithSchedule) {

      LocalDate startDate = shiftDate;
      LocalTime startTime = shareWithSchedule.getStartTime();
      LocalDateTime shareWithStartDateTime = startDate.atTime(startTime);

      LocalDate endDate = shiftDate;
      LocalTime endTime = shareWithSchedule.getEndTime();
      LocalDateTime shareWithEndDateTime = endDate.atTime(endTime);

      return DateTimeRange.of(shareWithStartDateTime, shareWithEndDateTime);
   }
}
