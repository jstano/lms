package com.stano.planner.engine.workcontent.kbirelated;

import com.unifocus.framework.datetimerange.DateTimeRange;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.DateUtil;
import com.stano.planner.util.TimeUtil;

import java.time.LocalDateTime;

public class WorkContentTrackerBean {

   private final LocalDateTime shiftStartDateTime;
   private final int periodLength;
   private final int periodsPerDay;

   private LocalDateTime startDateTime;
   private LocalDateTime endDateTime;
   private int minValue;

   public WorkContentTrackerBean(GeneratorParameters generatorParameters) {

      shiftStartDateTime = generatorParameters.getShiftDate().atTime(generatorParameters.getAssignmentShiftDetail().getStartTime());
      periodLength = generatorParameters.getPlannerSettings().getPeriodLength();
      periodsPerDay = generatorParameters.getPeriodsPerDay();
   }

   public LocalDateTime getShiftStartDateTime() {

      return shiftStartDateTime;
   }

   public LocalDateTime getStartDateTime() {

      return startDateTime;
   }

   public void setStartDateTime(LocalDateTime startDateTime) {

      this.startDateTime = startDateTime;
   }

   public LocalDateTime getEndDateTime() {

      return endDateTime;
   }

   public void setEndDateTime(LocalDateTime endDateTime) {

      this.endDateTime = endDateTime;
   }

   public int getMinValue() {

      return minValue;
   }

   public void setMinValue(int minValue) {

      this.minValue = minValue;
   }

   public DateTimeRange getDateTimeRange() {

      return DateTimeRange.of(startDateTime, endDateTime);
   }

   public int getStartingIndex() {

      int calculatedStartIndex = TimeUtil.convertTimeToIndexRoundDown(startDateTime.toLocalTime(), periodLength);

      if (startDateTimeOnTheNextDay()) {
         calculatedStartIndex += periodsPerDay;
      }

      return calculatedStartIndex;
   }

   public int getEndingIndex() {

      int calculatedEndIndex = TimeUtil.convertTimeToIndexRoundDown(endDateTime.toLocalTime(), periodLength);

      calculatedEndIndex += adjustIndexForFutureDays();
      return calculatedEndIndex;
   }

   private boolean startDateTimeOnTheNextDay() {

      return startDateTime.toLocalDate().isAfter(shiftStartDateTime.toLocalDate());
   }

   private int adjustIndexForFutureDays() {

      return DateUtil.daysBetween(shiftStartDateTime.toLocalDate(), endDateTime.toLocalDate()) * periodsPerDay;
   }
}
