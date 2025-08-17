package com.stano.planner.engine.entities;

public class ShiftRelatedStandardValue {
   private int id;
   private ShiftRelatedRange shiftRelatedRange;
   private Environment environment;
   private double value;

   public int getId() {
      return id;
   }

   public ShiftRelatedRange getShiftRelatedRange() {
      return shiftRelatedRange;
   }

   public Environment getEnvironment() {
      return environment;
   }

   public double getValue() {
      return value;
   }
}
