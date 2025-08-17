package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class FlowPattern {
   private int id;
   private Property property;
   private String name;
   private double totalPercent;
   private int totalUnits;
   private List<FlowPatternPeriod> flowPatternPeriod = new ArrayList<FlowPatternPeriod>();

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public Property getProperty() {
      return property;
   }

   public void setProperty(Property property) {
      this.property = property;
   }

   public String getName() {
      return name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public double getTotalPercent() {
      return totalPercent;
   }

   public void setTotalPercent(double totalPercent) {
      this.totalPercent = totalPercent;
   }

   public int getTotalUnits() {
      return totalUnits;
   }

   public void setTotalUnits(int totalUnits) {
      this.totalUnits = totalUnits;
   }

   public List<FlowPatternPeriod> getFlowPatternPeriod() {
      return flowPatternPeriod;
   }

   public void setFlowPatternPeriod(List<FlowPatternPeriod> flowPatternPeriod) {
      this.flowPatternPeriod = flowPatternPeriod;
   }

   public void replaceAllFlowPatternPeriods(List<FlowPatternPeriod> flowPatternPeriods) {
      flowPatternPeriod.clear();
      flowPatternPeriod.addAll(flowPatternPeriods);
   }
}
