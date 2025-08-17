package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class TaskStandard {
   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private String name;
   private TaskType taskType;
   private boolean generatesFullShift;
   private boolean rotationBased;
   private boolean includeOnChecklist;
   private String scheduleCode;
   private int allowSlideEarlierMinutes;
   private int allowSlideLaterMinutes;
   private int startNoEarlierThan;
   private int finishNoLaterThan;
   private boolean allowSplits;
   private Season season;
   private Double productivityPercentage;
   private List<TaskStandardStaffingLevels> taskStandardStaffingLevels = new ArrayList<TaskStandardStaffingLevels>();

   public int getId() {
      return id;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public String getName() {
      return name;
   }

   public TaskType getTaskType() {
      return taskType;
   }

   public boolean isGeneratesFullShift() {
      return generatesFullShift;
   }

   public boolean isRotationBased() {
      return rotationBased;
   }

   public boolean isIncludeOnChecklist() {
      return includeOnChecklist;
   }

   public String getScheduleCode() {
      return scheduleCode;
   }

   public int getAllowSlideEarlierMinutes() {
      return allowSlideEarlierMinutes;
   }

   public int getAllowSlideLaterMinutes() {
      return allowSlideLaterMinutes;
   }

   public int getStartNoEarlierThan() {
      return startNoEarlierThan;
   }

   public int getFinishNoLaterThan() {
      return finishNoLaterThan;
   }

   public boolean isAllowSplits() {
      return allowSplits;
   }

   public Season getSeason() {
      return season;
   }

   public Double getProductivityPercentage() {
      return productivityPercentage;
   }

   public List<TaskStandardStaffingLevels> getTaskStandardStaffingLevels() {
      return taskStandardStaffingLevels;
   }
}
