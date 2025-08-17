package com.stano.planner.engine.entities;

import java.time.LocalDate;

public class AssignmentEffectiveDate {
   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private LocalDate startDate;
   private LocalDate endDate;

   public int getId() {
      return id;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public LocalDate getStartDate() {
      return startDate;
   }

   public void setStartDate(LocalDate startDate) {
      this.startDate = startDate;
   }

   public LocalDate getEndDate() {
      return endDate;
   }

   public void setEndDate(LocalDate endDate) {
      this.endDate = endDate;
   }
}
