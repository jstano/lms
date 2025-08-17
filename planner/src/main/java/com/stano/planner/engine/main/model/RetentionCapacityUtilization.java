package com.stano.planner.engine.main.model;

public class RetentionCapacityUtilization {

   private final double retention;
   private final int capacity;
   private final double utilization;

   public RetentionCapacityUtilization(double retention, int capacity, double utilization) {

      this.retention = retention;
      this.capacity = capacity;
      this.utilization = utilization;
   }

   public double getRetention() {

      return retention;
   }

   public int getCapacity() {

      return capacity;
   }

   public double getUtilization() {

      return utilization;
   }
}
