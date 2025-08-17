package com.stano.planner.util;

import com.unifocus.framework.datetime.DateTimeConstants;

import java.time.LocalDate;
import java.time.Month;
import java.time.Year;
import java.time.temporal.ChronoUnit;

public class DateUtil {
   public static int daysBetween(LocalDate startDate, LocalDate endDate) {
      return (int)ChronoUnit.DAYS.between(startDate, endDate);
   }

   public static LocalDate correctEndOfFebruary(int month, int day, int year) {
      if (month == Month.FEBRUARY.getValue() && day == 29 && !Year.isLeap(year)) {
         return LocalDate.of(year, month, day - 1);
      }

      if (month == Month.FEBRUARY.getValue() && day == 28 && Year.isLeap(year)) {
         return LocalDate.of(year, month, day + 1);
      }

      return LocalDate.of(year, month, day);
   }
}
