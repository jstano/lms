package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.BeginningWorkSpreader;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.WorkSpreader;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRange;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Component
public class ClosingWorkDistributor implements Distributor {

   @Autowired private DistributionItemListCreator distributionItemListCreator;

   private final WorkSpreader workSpreader = new BeginningWorkSpreader();

   @Override
   public List<DistributionItem> distribute(double workInMinutes,
                                            ShiftRelatedStandard shiftRelatedStandard,
                                            GeneratorParameters generatorParameters) {

      DateTimeRangeWithPeriodLength shiftDateTimeRange = generatorParameters.getShiftDateRange();

      LocalDateTime shiftEndDateTime = shiftDateTimeRange.getDateTimeRange().getEndDateTime();
      LocalTime shiftEndTime = shiftEndDateTime.toLocalTime();

      LocalTime earliestStartTime = shiftRelatedStandard.getEarliestWorkStartTime();
      LocalTime latestEndTime = shiftRelatedStandard.getLatestWorkEndTime();
      if (earliestStartTime == null) {
         earliestStartTime = shiftEndTime;
      }
      if (latestEndTime == null) {
         latestEndTime = fixEndTime(earliestStartTime, workInMinutes, generatorParameters);
      }
      LocalDateTime earliestWorkStartDateTime = generatorParameters.getShiftDate().atTime(earliestStartTime);
      LocalDateTime latestWorkEndDateTime = generatorParameters.getShiftDate().atTime(latestEndTime);

      if (latestEndTime.isBefore(shiftEndTime)) {
         return distributionItemListCreator.createArray(generatorParameters);
      }

      DateTimeRangeWithPeriodLength adjustedDateTimeRange = getAdjustedDateTimeRange(shiftDateTimeRange,
                                                                                     DateTimeRange.of(earliestWorkStartDateTime,
                                                                                                      latestWorkEndDateTime));

      List<DistributionItem> distributionArray = distributionItemListCreator.createArray(generatorParameters);

      workSpreader.populateArrayWithWorkMinutes(workInMinutes, generatorParameters, adjustedDateTimeRange, distributionArray);

      return distributionArray;
   }

   private DateTimeRangeWithPeriodLength getAdjustedDateTimeRange(final DateTimeRangeWithPeriodLength shiftDateTimeRange,
                                                                  final DateTimeRange workDateTimeRange) {

      LocalDateTime endDateTime = getLatestTime(shiftDateTimeRange.getDateTimeRange().getEndDateTime(),
                                                workDateTimeRange.getEndDateTime());

      return DateTimeRangeWithPeriodLength.of(workDateTimeRange.getStartDateTime(),
                                              endDateTime,
                                              shiftDateTimeRange.getPeriodLengthInMinutes());
   }

   private LocalDateTime getLatestTime(final LocalDateTime shiftEndDateTime,
                                       final LocalDateTime latestWorkEndDateTime) {

      if (latestWorkEndDateTime.isAfter(shiftEndDateTime)) {
         return latestWorkEndDateTime;
      }

      return shiftEndDateTime;
   }

   static class StandardNotConfiguredException extends IllegalArgumentException {
      StandardNotConfiguredException(String message) {
         super(message);
      }
   }


   private LocalTime fixEndTime(LocalTime earliestStartTime, double workMinutes, GeneratorParameters generatorParameters) {

      int maxDurationInMinutes = generatorParameters.getPlannerModel().getMaxDurationMinutesForDynamicWork();

      if (workMinutes > maxDurationInMinutes) {
         return earliestStartTime.plusMinutes(maxDurationInMinutes);
      }

      int periodLength = generatorParameters.getPlannerSettings().getPeriodLength();
      int adjustmentMinutes = workMinutes % periodLength == 0 ? (int)workMinutes : (((int)workMinutes / periodLength) + 1) * periodLength;

      return earliestStartTime.plusMinutes(adjustmentMinutes);
   }
}
