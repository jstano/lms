package com.stano.planner.engine.entities;

import java.time.LocalDate;

public class DynamicSpreadValue {
   private int id;
   private KBI kbi;
   private LocalDate statDate;
   private ValueType type;
   private int periodNo;
   private int value;

   public int getId() {
      return id;
   }

   public KBI getKbi() {
      return kbi;
   }

   public LocalDate getStatDate() {
      return statDate;
   }

   public ValueType getType() {
      return type;
   }

   public int getPeriodNo() {
      return periodNo;
   }

   public int getValue() {
      return value;
   }
}
