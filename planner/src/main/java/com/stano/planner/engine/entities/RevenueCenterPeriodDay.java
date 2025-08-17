package com.stano.planner.engine.entities;

import com.unifocus.framework.datetimerange.DateTimeRange;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

public class RevenueCenterPeriodDay {
   private int id;
   private RevenueCenterPeriodStandardSet revenueCenterPeriodStandardSet;
   private DayOfWeek dayOfWeek;
   private LocalTime startTime;
   private LocalTime endTime;
   private int capacity;
   private LocalTime retention;
   private double utilization;
   private boolean open;
   private int minVolume;

   public int getId() {
      return id;
   }

   public RevenueCenterPeriodStandardSet getRevenueCenterPeriodStandardSet() {
      return revenueCenterPeriodStandardSet;
   }

   public DayOfWeek getDayOfWeek() {
      return dayOfWeek;
   }

   public LocalTime getStartTime() {
      return startTime;
   }

   public LocalTime getEndTime() {
      return endTime;
   }

   public int getCapacity() {
      return capacity;
   }

   public LocalTime getRetention() {
      return retention;
   }

   public double getUtilization() {
      return utilization;
   }

   public boolean isOpen() {
      return open;
   }

   public int getMinVolume() {
      return minVolume;
   }

   public DateTimeRange toDateTimeRange(LocalDate date) {
      if (startTime != null && endTime != null) {
         if (!endTime.isAfter(startTime)) {
            return DateTimeRange.of(date.atTime(startTime),
                                    date.plusDays(1).atTime(endTime));
         }

         return DateTimeRange.of(date.atTime(startTime),
                                 date.atTime(endTime));
      }

      return null;
   }
}
