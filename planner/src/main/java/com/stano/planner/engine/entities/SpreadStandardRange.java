package com.stano.planner.engine.entities;

import java.util.List;

public class SpreadStandardRange {
   private int id;
   private SpreadStandard spreadStandard;
   private int fromVolume;
   private int toVolume;
   private List<SpreadStandardValue> spreadStandardValues;
   private List<DynamicSpreadStandard> dynamicSpreadStandards;

   public int getId() {
      return id;
   }

   public SpreadStandard getSpreadStandard() {
      return spreadStandard;
   }

   public int getFromVolume() {
      return fromVolume;
   }

   public int getToVolume() {
      return toVolume;
   }

   public List<SpreadStandardValue> getSpreadStandardValues() {
      return spreadStandardValues;
   }

   public List<DynamicSpreadStandard> getDynamicSpreadStandards() {
      return dynamicSpreadStandards;
   }

   public List<? extends FilterableSpreadStandard> getSpreadStandardsForFilter() {
      return spreadStandard.getSpreadStandardType() == SpreadStandardType.FIXED
             ? spreadStandardValues
             : dynamicSpreadStandards;
   }

   public boolean containsValue(int value) {
      return value >= fromVolume && value <= toVolume;
   }
}
