package com.stano.planner.engine.entities;

import com.unifocus.framework.datetime.DateTimeConstants;

public enum PeriodLength {
   FIVE(5),
   TEN(10),
   FIFTEEN(15),
   THIRTY(30);

   final int minutesPerPeriod;

   PeriodLength(int minutesPerPeriod) {
      this.minutesPerPeriod = minutesPerPeriod;
   }

   public int getMinutesPerPeriod() {
      return minutesPerPeriod;
   }

   public int getPeriodsPerHour() {
      return DateTimeConstants.MINUTES_PER_HOUR / minutesPerPeriod;
   }

   public int getPeriodsPerDay() {
      return (DateTimeConstants.MINUTES_PER_HOUR / minutesPerPeriod) * DateTimeConstants.HOURS_PER_DAY;
   }

   public static PeriodLength fromMinutes(int minutes) {
      for (PeriodLength periodLength : values()) {

         if (periodLength.minutesPerPeriod == minutes) {
            return periodLength;
         }
      }

      throw new IllegalArgumentException("The number of minutes is not valid.");
   }
}
