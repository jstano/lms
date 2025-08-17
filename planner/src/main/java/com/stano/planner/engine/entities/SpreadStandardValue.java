package com.stano.planner.engine.entities;

import java.util.List;

public class SpreadStandardValue implements FilterableSpreadStandard {
   private int id;
   private SpreadStandardRange spreadStandardRange;
   private Environment environment;
   private List<Integer> spreadValues;

   public int getId() {
      return id;
   }

   public SpreadStandardRange getSpreadStandardRange() {
      return spreadStandardRange;
   }

   public Environment getEnvironment() {
      return environment;
   }

   public List<Integer> getSpreadValues() {
      return spreadValues;
   }
}
