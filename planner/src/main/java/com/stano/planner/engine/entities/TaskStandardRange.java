package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class TaskStandardRange {
   private int id;
   private TaskStandardDetail taskStandardDetail;
   private int fromVolume;
   private int toVolume;
   private List<TaskStandardFrequency> taskStandardFrequencies = new ArrayList<TaskStandardFrequency>();

   public int getId() {
      return id;
   }

   public TaskStandardDetail getTaskStandardDetail() {
      return taskStandardDetail;
   }

   public int getFromVolume() {
      return fromVolume;
   }

   public int getToVolume() {
      return toVolume;
   }

   public List<TaskStandardFrequency> getTaskStandardFrequencies() {
      return taskStandardFrequencies;
   }

   public boolean containsValue(int value) {
      return value >= fromVolume && value <= toVolume;
   }
}
