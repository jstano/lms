package com.stano.planner.engine.entities;

import java.time.LocalDate;

public class CalendarPlanDate {
   private int id;
   private CalendarPlan calendarPlan;
   private LocalDate startDate;
   private LocalDate endDate;

   public int getId() {
      return id;
   }

   public LocalDate getStartDate() {
      return startDate;
   }

   public LocalDate getEndDate() {
      return endDate;
   }
}
