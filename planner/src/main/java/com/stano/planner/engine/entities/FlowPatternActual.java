package com.stano.planner.engine.entities;

import java.time.LocalDate;

public class FlowPatternActual {
   private int id;
   private FlowPattern flowPattern;
   private LocalDate statDate;
   private int periodNo;
   private Integer actualValue;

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

   public LocalDate getStatDate() {
      return statDate;
   }

   public void setStatDate(LocalDate statDate) {
      this.statDate = statDate;
   }

   public int getPeriodNo() {
      return periodNo;
   }

   public void setPeriodNo(int periodNo) {
      this.periodNo = periodNo;
   }

   public Integer getActualValue() {
      return actualValue;
   }

   public void setActualValue(Integer actualValue) {
      this.actualValue = actualValue;
   }
}
