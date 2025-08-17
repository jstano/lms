package com.stano.planner.util;

import com.unifocus.framework.datetime.DateTimeConstants;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class TimeUtil {
   public static double durationInFractionalHours(LocalTime startTime, LocalTime endTime) {
      long startMillis = startTime.toSecondOfDay() * 1000L;
      long endMillis = endTime.toSecondOfDay() * 1000L;
      final double MILLIS_PER_HOUR = 3_600_000.0;

      if (startMillis > endMillis) {
         // Wraps past midnight
         return 24.0 - ((startMillis - endMillis) / MILLIS_PER_HOUR);
      }

      return (endMillis - startMillis) / MILLIS_PER_HOUR;
   }

   public static long getMilliSeconds(LocalTime localTime) {
      return localTime.toSecondOfDay() * 1000L +
             localTime.getNano() / 1_000_000L;
   }

   public static double durationInFractionalHours(LocalDateTime startDateTime, LocalDateTime endDateTime) {
      long daysBetween = ChronoUnit.DAYS.between(startDateTime.toLocalDate(), endDateTime.toLocalDate());
      long startMillis = startDateTime.toLocalTime().toSecondOfDay() * 1000L;
      long endMillis = endDateTime.toLocalTime().toSecondOfDay() * 1000L;

      final double MILLIS_PER_HOUR = 3_600_000.0;

      return (daysBetween * 24) + (endMillis - startMillis) / MILLIS_PER_HOUR;
   }

   public static int convertTimeToIndexRoundDown(LocalTime time, int periodLengthInMinutes) {
      checkThatTimeAndPeriodAreValid(time, periodLengthInMinutes);

      return calculateTimeInMinutes(time) / periodLengthInMinutes;
   }

   private static void checkThatTimeAndPeriodAreValid(LocalTime time, int periodLengthInMinutes) {
      if (DateTimeConstants.MINUTES_PER_HOUR % periodLengthInMinutes != 0) {
         throw new IllegalArgumentException("Period Length must be a factor of the total minutes in an Hour");
      }

      if (time == null) {
         throw new IllegalArgumentException("The time must not be null");
      }
   }

   private static int calculateTimeInMinutes(LocalTime time) {
      return ((time.getHour() * DateTimeConstants.MINUTES_PER_HOUR) + time.getMinute());
   }
}
