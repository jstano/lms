package com.stano.planner.engine.entities;

public class RecurringVariableWork {
   private int id;
   private RecurringTaskStandard recurringTaskStandard;
   private int fromVolume;
   private int toVolume;
   private double baseHours;
   private double additionalHours;
   private int perNumberUnits;

   public int getId() {
      return id;
   }

   public RecurringTaskStandard getRecurringTaskStandard() {
      return recurringTaskStandard;
   }

   public int getFromVolume() {
      return fromVolume;
   }

   public int getToVolume() {
      return toVolume;
   }

   public double getBaseHours() {
      return baseHours;
   }

   public double getAdditionalHours() {
      return additionalHours;
   }

   public int getPerNumberUnits() {
      return perNumberUnits;
   }
}
