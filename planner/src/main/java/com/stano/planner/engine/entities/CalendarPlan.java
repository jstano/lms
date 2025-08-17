package com.stano.planner.engine.entities;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CalendarPlan {
   private int id;
   private Property property;
   private String name;
   private int calYear;
   private boolean sunOpen;
   private boolean monOpen;
   private boolean tueOpen;
   private boolean wedOpen;
   private boolean thuOpen;
   private boolean friOpen;
   private boolean satOpen;
   private List<CalendarPlanDate> closedDates = new ArrayList<>();

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getName() {
      return name;
   }

   public boolean isOpenOnDate(LocalDate date) {
      if (!isOpenOnDayOfWeek(date.getDayOfWeek())) {
         return false;
      }

      for (CalendarPlanDate calendarPlanDate : closedDates) {
         if (isDateWithinCalendarPlanDate(date, calendarPlanDate)) {
            return false;
         }
      }

      return true;
   }

   private boolean isOpenOnDayOfWeek(DayOfWeek dayOfWeek) {
      return switch (dayOfWeek) {
         case SUNDAY -> sunOpen;
         case MONDAY -> monOpen;
         case TUESDAY -> tueOpen;
         case WEDNESDAY -> wedOpen;
         case THURSDAY -> thuOpen;
         case FRIDAY -> friOpen;
         case SATURDAY -> satOpen;
      };
   }

   private boolean isDateWithinCalendarPlanDate(LocalDate dateToCheck, CalendarPlanDate calendarPlanDate) {
      LocalDate startDate = calendarPlanDate.getStartDate().withYear(dateToCheck.getYear());
      LocalDate endDate = calendarPlanDate.getEndDate().withYear(dateToCheck.getYear());
      return !dateToCheck.isBefore(startDate) && !dateToCheck.isAfter(endDate);
   }
}
