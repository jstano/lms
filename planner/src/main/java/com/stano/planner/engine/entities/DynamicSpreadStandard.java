package com.stano.planner.engine.entities;

public class DynamicSpreadStandard implements FilterableSpreadStandard {
   private int id;
   private Environment environment;
   private SpreadStandardRange spreadStandardRange;
   private double value;

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public Environment getEnvironment() {
      return environment;
   }

   public void setEnvironment(Environment environment) {
      this.environment = environment;
   }

   public SpreadStandardRange getSpreadStandardRange() {
      return spreadStandardRange;
   }

   public void setSpreadStandardRange(SpreadStandardRange spreadStandardRange) {
      this.spreadStandardRange = spreadStandardRange;
   }

   public double getValue() {
      return value;
   }

   public void setValue(double value) {
      this.value = value;
   }
}
