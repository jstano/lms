package com.stano.planner.engine.entities;

public class ShiftCategory {
   private int id;
   private Property property;
   private String name;
   private String code;
   private ShiftCategory trainingShiftCategory;
   private boolean includeInProductivity;
   private boolean trainingShift;
   private boolean contractShift;
   private boolean autoSyncScheduledHours;
   private boolean autoCalculateCosts;

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getName() {
      return name;
   }

   public String getCode() {
      return code;
   }

   public ShiftCategory getTrainingShiftCategory() {
      return trainingShiftCategory;
   }

   public boolean isIncludeInProductivity() {
      return includeInProductivity;
   }

   public boolean isTrainingShift() {
      return trainingShift;
   }

   public boolean isContractShift() {
      return contractShift;
   }

   public boolean isAutoSyncScheduledHours() {
      return autoSyncScheduledHours;
   }

   public boolean isAutoCalculateCosts() {
      return autoCalculateCosts;
   }
}
