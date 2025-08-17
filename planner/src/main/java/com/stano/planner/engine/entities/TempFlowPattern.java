package com.stano.planner.engine.entities;

import java.time.LocalDate;

public class TempFlowPattern {
   private int id;
   private KBI kbi;
   private LocalDate date;
   private FlowPattern flowPattern;

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public KBI getKbi() {
      return kbi;
   }

   public void setKbi(KBI kbi) {
      this.kbi = kbi;
   }

   public LocalDate getDate() {
      return date;
   }

   public void setDate(LocalDate date) {
      this.date = date;
   }

   public FlowPattern getFlowPattern() {
      return flowPattern;
   }

   public void setFlowPattern(FlowPattern flowPattern) {
      this.flowPattern = flowPattern;
   }
}
