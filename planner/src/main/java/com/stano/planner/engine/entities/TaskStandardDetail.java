package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class TaskStandardDetail {
   private int id;
   private ShiftRelatedStandard shiftRelatedStandard;
   private String name;
   private String description;
   private int numberOfItems;
   private double reasonableExpectancy;
   private List<TaskStandardRange> taskStandardRanges = new ArrayList<TaskStandardRange>();

   public int getId() {
      return id;
   }

   public ShiftRelatedStandard getShiftRelatedStandard() {
      return shiftRelatedStandard;
   }

   public String getName() {
      return name;
   }

   public String getDescription() {
      return description;
   }

   public int getNumberOfItems() {
      return numberOfItems;
   }

   public double getReasonableExpectancy() {
      return reasonableExpectancy;
   }

   public List<TaskStandardRange> getTaskStandardRanges() {
      return taskStandardRanges;
   }
}
