package com.stano.planner.engine.entities;

import java.time.LocalDateTime;

public class PlannedShiftWorkContent {
   private int id;
   private PlannedShift plannedShift;
   private WorkContent workContent;
   private LocalDateTime workStart;
   private LocalDateTime workEnd;
   private double workHours;

   public int getId() {
      return id;
   }

   public PlannedShift getPlannedShift() {
      return plannedShift;
   }

   public WorkContent getWorkContent() {
      return workContent;
   }

   public LocalDateTime getWorkStart() {
      return workStart;
   }

   public LocalDateTime getWorkEnd() {
      return workEnd;
   }

   public double getWorkHours() {
      return workHours;
   }
}
