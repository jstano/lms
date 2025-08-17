package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.EndingWorkSpreader;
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
public class OpeningWorkDistributor implements Distributor {

   @Autowired private DistributionItemListCreator distributionItemListCreator;

   private final WorkSpreader workSpreader = new EndingWorkSpreader();

   @Override
   public List<DistributionItem> distribute(double workInMinutes, ShiftRelatedStandard shiftRelatedStandard, GeneratorParameters generatorParameters) {

      DateTimeRangeWithPeriodLength shiftDateTimeRange = generatorParameters.getShiftDateRange();

      LocalDateTime shiftStartDateTime = shiftDateTimeRange.getDateTimeRange().getStartDateTime();
      LocalTime shiftStartTime = shiftStartDateTime.toLocalTime();

      LocalTime earliestStartTime = shiftRelatedStandard.getEarliestWorkStartTime();
      LocalTime latestEndTime = shiftRelatedStandard.getLatestWorkEndTime();
      if (latestEndTime == null) {
         latestEndTime = shiftStartTime;
      }
      if (earliestStartTime == null) {
         earliestStartTime = fixStartTime(latestEndTime, workInMinutes, generatorParameters);
      }
      LocalDateTime earliestWorkStartDateTime = generatorParameters.getShiftDate().atTime(earliestStartTime);
      LocalDateTime latestWorkEndDateTime = generatorParameters.getShiftDate().atTime(latestEndTime);

      if (earliestStartTime.isAfter(shiftStartTime)) {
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

      LocalDateTime startDateTime = getEarliestTime(shiftDateTimeRange.getDateTimeRange().getStartDateTime(),
                                                    workDateTimeRange.getStartDateTime());

      return DateTimeRangeWithPeriodLength.of(startDateTime,
                                              workDateTimeRange.getEndDateTime(),
                                              shiftDateTimeRange.getPeriodLengthInMinutes());
   }

   private LocalDateTime getEarliestTime(final LocalDateTime shiftStartDateTime,
                                         final LocalDateTime earliestWorkStartDateTime) {

      if (earliestWorkStartDateTime.isBefore(shiftStartDateTime)) {
         return earliestWorkStartDateTime;
      }

      return shiftStartDateTime;
   }

   private LocalTime fixStartTime(LocalTime latestEndTime, double workMinutes, GeneratorParameters generatorParameters) {

      int maxDurationInMinutes = generatorParameters.getPlannerModel().getMaxDurationMinutesForDynamicWork();

      if (workMinutes > maxDurationInMinutes) {
         return latestEndTime.minusMinutes(maxDurationInMinutes);
      }

      int periodLength = generatorParameters.getPlannerSettings().getPeriodLength();
      int adjustmentMinutes = workMinutes % periodLength == 0 ? (int)workMinutes : (((int)workMinutes / periodLength) + 1) * periodLength;

      return latestEndTime.minusMinutes(adjustmentMinutes);
   }
}
