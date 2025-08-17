package com.stano.planner.engine.entities;

import org.joda.time.LocalDate;

public class SeasonPeriod {
   private int id;
   private Season season;
   private LocalDate startDate;
   private LocalDate endDate;

   public int getId() {
      return id;
   }

   public Season getSeason() {
      return season;
   }

   public LocalDate getStartDate() {
      return startDate;
   }

   public LocalDate getEndDate() {
      return endDate;
   }
}
