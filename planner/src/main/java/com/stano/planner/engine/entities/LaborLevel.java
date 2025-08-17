package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class LaborLevel {
   private int id;
   private Property property;
   private LaborLevel parentLaborLevel;
   private int level;
   private boolean job;
   private String pluralName;
   private String singularName;
   private List<LaborLevel> subLevels = new ArrayList<LaborLevel>();

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public LaborLevel getParentLaborLevel() {
      return parentLaborLevel;
   }

   public int getLevel() {
      return level;
   }

   public boolean isJob() {
      return job;
   }

   public String getPluralName() {
      return pluralName;
   }

   public String getSingularName() {
      return singularName;
   }

   public List<LaborLevel> getSubLevels() {
      return subLevels;
   }
}
