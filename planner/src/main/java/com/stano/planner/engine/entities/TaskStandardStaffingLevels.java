package com.stano.planner.engine.entities;

public class TaskStandardStaffingLevels {
   private int id;
   private CoverCountType coverCountType;
   private TaskStandard taskStandard;
   private int fromCovers;
   private int toCovers;
   private int minEmployees;
   private int maxEmployees;
   private int numberEmployees;
   private int additionalEmployees;
   private int perNumberGuests;
   private Double allowedServiceOveragePercent;

   public int getId() {
      return id;
   }

   public CoverCountType getCoverCountType() {
      return coverCountType;
   }

   public TaskStandard getTaskStandard() {
      return taskStandard;
   }

   public int getFromCovers() {
      return fromCovers;
   }

   public int getToCovers() {
      return toCovers;
   }

   public int getMinEmployees() {
      return minEmployees;
   }

   public int getMaxEmployees() {
      return maxEmployees;
   }

   public int getNumberEmployees() {
      return numberEmployees;
   }

   public int getAdditionalEmployees() {
      return additionalEmployees;
   }

   public int getPerNumberGuests() {
      return perNumberGuests;
   }

   public Double getAllowedServiceOveragePercent() {
      return allowedServiceOveragePercent;
   }
}
