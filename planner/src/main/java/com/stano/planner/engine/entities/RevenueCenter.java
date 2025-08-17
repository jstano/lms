package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class RevenueCenter {
   private int id;
   private Property property;
   private String name;
   private List<RevenueCenterPeriod> revenueCenterPeriods = new ArrayList<>();

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getName() {
      return name;
   }

   public List<RevenueCenterPeriod> getRevenueCenterPeriods() {
      return revenueCenterPeriods;
   }
}
