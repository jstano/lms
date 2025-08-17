package com.stano.planner.engine.entities;

import java.time.DayOfWeek;

public class Environment {
   private int id;
   private Property property;
   private String name;
   private DayOfWeek dayOfWeek;
   private boolean ignoreDOW;
   private boolean systemEnv;
   private String comment;

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getName() {
      return name;
   }

   public DayOfWeek getDayOfWeek() {
      return dayOfWeek;
   }

   public boolean isIgnoreDOW() {
      return ignoreDOW;
   }

   public boolean isSystemEnv() {
      return systemEnv;
   }

   public String getComment() {
      return comment;
   }
}
