package com.stano.planner.engine.entities;

import com.stano.planner.util.TimeUtil;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.datetimerange.DateTimeRange;
import com.unifocus.framework.numbers.Numbers;

import java.time.LocalDate;
import java.time.LocalTime;

public class AssignmentShiftDetail {
   private int id;
   private AssignmentShift assignmentShift;
   private Environment environment;
   private LocalTime startTime;
   private LocalTime endTime;
   private double hoursBefore;
   private double hoursAfter;
   private int minNumberOfShifts;
   private int shiftGroupingForSameEvent;
   private int weightingFactor;

   public int getId() {
      return id;
   }

   public AssignmentShift getAssignmentShift() {
      return assignmentShift;
   }

   public Environment getEnvironment() {
      return environment;
   }

   public LocalTime getStartTime() {
      return startTime;
   }

   public LocalTime getEndTime() {
      return endTime;
   }

   public double getHoursBefore() {
      return hoursBefore;
   }

   public double getHoursAfter() {
      return hoursAfter;
   }

   public int getMinNumberOfShifts() {
      return minNumberOfShifts;
   }

   public int getShiftGroupingForSameEvent() {
      return shiftGroupingForSameEvent;
   }

   public int getWeightingFactor() {
      return weightingFactor;
   }

   public double getShiftLength() {
      return startTime.equals(endTime) ? DateTimeConstants.HOURS_PER_DAY : TimeUtil.durationInFractionalHours(startTime, endTime);
   }

   public DateTimeRange toDateTimeRange(LocalDate date) {
      if (endTime.compareTo(startTime) <= 0) {
         return DateTimeRange.of(date.atTime(startTime),
                                 date.plusDays(1).atTime(endTime));
      }

      return DateTimeRange.of(date.atTime(startTime),
                              date.atTime(endTime));
   }

   public boolean hasTimes() {
      return startTime != null && endTime != null;
   }

   public int getMinutesBefore() {
      return Numbers.round(hoursBefore * DateTimeConstants.MINUTES_PER_HOUR);
   }

   public int getMinutesAfter() {
      return Numbers.round(hoursAfter * DateTimeConstants.MINUTES_PER_HOUR);
   }
}
