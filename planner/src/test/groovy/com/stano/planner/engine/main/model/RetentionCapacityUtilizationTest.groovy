package com.stano.planner.engine.main.model


import spock.lang.Specification

public class RetentionCapacityUtilizationTest extends Specification {

   void testRetentionCapacityUtilization() {

      double retention = 0.75
      int capacity = 500
      double utilization = 0.85

      def retentionCapacityUtilization = new RetentionCapacityUtilization(retention, capacity, utilization)

      expect:
      retentionCapacityUtilization.retention == retention
      retentionCapacityUtilization.capacity == capacity
      retentionCapacityUtilization.utilization == utilization
   }
}
