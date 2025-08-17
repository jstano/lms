package com.stano.planner.engine.entities;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RevenueCenterPeriodStandardSet {
   private int id;
   private StandardSet standardSet;
   private RevenueCenterPeriod revenueCenterPeriod;
   private CalendarPlan calendarPlan;
   private KBI captureRatioKBI;
   private List<RevenueCenterPeriodDay> days = new ArrayList<>();

   public int getId() {
      return id;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public RevenueCenterPeriod getRevenueCenterPeriod() {
      return revenueCenterPeriod;
   }

   public CalendarPlan getCalendarPlan() {
      return calendarPlan;
   }

   public KBI getCaptureRatioKBI() {
      return captureRatioKBI;
   }

   public List<RevenueCenterPeriodDay> getDays() {
      return days;
   }

   public Optional<RevenueCenterPeriodDay> findDay(LocalDate date) {
      DayOfWeek dayOfWeek = date.getDayOfWeek();

      for (RevenueCenterPeriodDay revenueCenterPeriodDay : days) {
         if (revenueCenterPeriodDay.getDayOfWeek() == dayOfWeek) {
            return Optional.of(revenueCenterPeriodDay);
         }
      }
      return Optional.empty();
   }
}
