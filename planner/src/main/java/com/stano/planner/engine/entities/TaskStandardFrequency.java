package com.stano.planner.engine.entities;

public class TaskStandardFrequency {
   private int id;
   private TaskStandardRange taskStandardRange;
   private Environment environment;
   private int frequency;

   public int getId() {
      return id;
   }

   public TaskStandardRange getTaskStandardRange() {
      return taskStandardRange;
   }

   public Environment getEnvironment() {
      return environment;
   }

   public int getFrequency() {
      return frequency;
   }
}
