package com.stano.planner.engine.entities;

public class PlannedShiftWeightingCalculator {
   private int id;
   private Property property;
   private PlannedShiftWeightingCalculatorType calculatorType;
   private Integer overrideMasterWeightingFactor;

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public PlannedShiftWeightingCalculatorType getCalculatorType() {
      return calculatorType;
   }

   public Integer getOverrideMasterWeightingFactor() {
      return overrideMasterWeightingFactor;
   }
}
