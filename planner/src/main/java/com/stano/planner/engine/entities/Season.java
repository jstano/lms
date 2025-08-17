package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class Season {
   private int id;
   private Property property;
   private String name;
   private List<SeasonPeriod> periods = new ArrayList<SeasonPeriod>();

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getName() {
      return name;
   }

   public List<SeasonPeriod> getPeriods() {
      return periods;
   }
}
