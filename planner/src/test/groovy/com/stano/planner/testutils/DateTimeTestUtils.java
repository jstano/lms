package com.stano.planner.testutils;

import com.unifocus.framework.datetimerange.DateTimeRange;
import com.unifocus.framework.timerange.TimeRange;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.TimeZone;

public final class DateTimeTestUtils {
   public static LocalDateTime ldt(int year, int month, int day, int hour, int minute) {
      return LocalDateTime.of(year, month, day, hour, minute);
   }

   public static LocalDateTime ldt(int year, int month, int day) {
      return ldt(year, month, day, 0, 0);
   }

   public static LocalDateTime ldt(LocalDate date, int hour, int minute) {
      return date.atTime(lt(hour, minute));
   }

   public static LocalDateTime ldt(LocalDate date, LocalTime time) {
      return date.atTime(time);
   }

   public static LocalDate date(int year, int month, int day) {
      return LocalDate.of(year, month, day);
   }

   public static LocalDate ld(int year, int month, int day) {
      return date(year, month, day);
   }

   public static LocalTime lt(int hour, int minute) {
      return LocalTime.of(hour, minute);
   }

   public static LocalTime lt(String time) {
      return LocalTime.parse(time);
   }

   public static TimeRange tr(LocalTime startTime, LocalTime endTime) {
      return TimeRange.of(startTime, endTime);
   }

   public static DateTimeRange dtr(LocalDateTime startDateTime, LocalDateTime endDateTime) {
      return DateTimeRange.of(startDateTime, endDateTime);
   }

   public static String getTimeZoneIdWithOffset(int hoursOffset) {
      return ZoneId.ofOffset("GMT", ZoneOffset.ofHours(TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60 / 60 / 1000 + hoursOffset)).getId();
   }

   private DateTimeTestUtils() {
   }
}
