package com.stano.planner.engine.entities;

public class FlowPatternPeriod {
   private int id;
   private FlowPattern flowPattern;
   private double patternValue;
   private Integer actualValue;
   private int periodNo;

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public FlowPattern getFlowPattern() {
      return flowPattern;
   }

   public void setFlowPattern(FlowPattern flowPattern) {
      this.flowPattern = flowPattern;
   }

   public double getPatternValue() {
      return patternValue;
   }

   public void setPatternValue(double patternValue) {
      this.patternValue = patternValue;
   }

   public Integer getActualValue() {
      return actualValue;
   }

   public void setActualValue(Integer actualValue) {
      this.actualValue = actualValue;
   }

   public int getPeriodNo() {
      return periodNo;
   }

   public void setPeriodNo(int periodNo) {
      this.periodNo = periodNo;
   }
}
