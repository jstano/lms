package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static java.util.stream.Collectors.toList;

public class Assignment {
   private static final String NAME_PATH_SEPARATOR = "\\";

   private int id;
   private Property property;
   private Assignment parentAssignment;
   private String name;
   private String code;
   private LaborLevel level;
   private List<Assignment> assignments = new ArrayList<>();
   private List<AssignmentShift> shifts = new ArrayList<>();
   private List<AssignmentMinMaxCoverage> assignmentMinMaxCoverages = new ArrayList<>();
   private List<SalariedStandard> salariedStandards = new ArrayList<>();
   private List<RecurringTaskStandard> recurringTaskStandards = new ArrayList<>();
   private List<SpreadStandard> spreadStandards = new ArrayList<>();
   private List<AssignmentEffectiveDate> effectiveDates = new ArrayList<>();
   private List<AssignmentPlannerSettings> assignmentPlannerSettings = new ArrayList<>();
   private List<TaskStandard> taskStandards = new ArrayList<>();

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public Assignment getParentAssignment() {
      return parentAssignment;
   }

   public String getName() {
      return name;
   }

   public String getCode() {
      return code;
   }

   public LaborLevel getLevel() {
      return level;
   }

   public Assignment getJob() {
      Assignment assignment = this;
      while (assignment != null && !assignment.isJob()) {
         assignment = assignment.getParentAssignment();
      }

      return assignment;
   }

   public boolean isJob() {
      return getLevel() != null && getLevel().isJob();
   }

   public boolean isAssignment() {
      return getLevel() == null;
   }

   public List<AssignmentShift> getShifts() {
      return shifts;
   }

   public List<SalariedStandard> getSalariedStandards() {
      return salariedStandards;
   }

   public List<AssignmentShift> getShiftsForStandardSet(StandardSet standardSet) {
      return shifts.stream().filter(shift -> shift.getStandardSet().getId() == standardSet.getId()).collect(toList());
   }

   public SalariedStandard getSalariedStandardsForStandardSetAndShift(StandardSet standardSet, AssignmentShift assignmentShift) {
      for (SalariedStandard salariedStandard : salariedStandards) {
         if (salariedStandard.getStandardSet().getId() == standardSet.getId() &&
             salariedStandard.getAssignmentShift().getId() == assignmentShift.getId()) {
            return salariedStandard;
         }
      }

      return null;
   }

   public List<Assignment> getAssignments() {
      return assignments;
   }

   public List<RecurringTaskStandard> getRecurringTaskStandards() {
      return recurringTaskStandards;
   }

   public List<SpreadStandard> getSpreadStandards() {
      return spreadStandards;
   }

   public List<SpreadStandard> getSpreadStandards(StandardSet standardSet) {
      return spreadStandards.stream()
                            .filter(standard -> standard.getStandardSet() == standardSet)
                            .collect(toList());
   }

   public List<AssignmentMinMaxCoverage> getAssignmentMinMaxCoverages() {
      return assignmentMinMaxCoverages;
   }

   public void setAssignmentMinMaxCoverages(List<AssignmentMinMaxCoverage> assignmentMinMaxCoverages) {
      this.assignmentMinMaxCoverages = assignmentMinMaxCoverages;
   }

   public List<AssignmentPlannerSettings> getAssignmentPlannerSettings() {
      return assignmentPlannerSettings;
   }

   public AssignmentPlannerSettings getPlannerSettings(StandardSet standardSet) {
      for (AssignmentPlannerSettings plannerSettings : getAssignmentPlannerSettings()) {
         if (plannerSettings.getStandardSet().getId() == standardSet.getId()) {
            return plannerSettings;
         }
      }
      throw new IllegalStateException(String.format("Unable to locate an AssignmentPlannerSettings record for assignment '%s' and StandardSet '%s'",
                                                    getFullNameWithProperty(),
                                                    standardSet.getName()));
   }

   public List<AssignmentEffectiveDate> getEffectiveDates() {
      return effectiveDates;
   }

   public List<TaskStandard> getTaskStandards() {
      return taskStandards;
   }

   public List<AssignmentEffectiveDate> getEffectiveDatesByStandardSet(StandardSet standardSet) {
      List<AssignmentEffectiveDate> effectiveDateSubList = new ArrayList<>();

      for (AssignmentEffectiveDate assignmentEffectiveDate : effectiveDates) {
         if (assignmentEffectiveDate.getStandardSet() == null) {
            continue;
         }

         if (assignmentEffectiveDate.getStandardSet().getId() == standardSet.getId()) {
            effectiveDateSubList.add(assignmentEffectiveDate);
         }
      }
      return effectiveDateSubList;
   }

   public void setEffectiveDatesByStandardSet(List<AssignmentEffectiveDate> newEffectiveDates, StandardSet standardSet) {
      removeEffectiveDatesForStandardSet(standardSet);

      for (AssignmentEffectiveDate effectiveDate : newEffectiveDates) {
         effectiveDates.add(effectiveDate);
      }
   }

   private void removeEffectiveDatesForStandardSet(StandardSet standardSet) {
      for (Iterator<AssignmentEffectiveDate> iterator = effectiveDates.iterator(); iterator.hasNext(); ) {
         AssignmentEffectiveDate effectiveDate = iterator.next();

         if (effectiveDate.getStandardSet() == null) {
            continue;
         }

         if (effectiveDate.getStandardSet().getId() == standardSet.getId()) {
            iterator.remove();
         }
      }
   }

   public String getFullName() {
      return parentAssignment == null || parentAssignment.getId() == 0 ? name : createFullName();
   }

   public String getFullNameWithProperty() {
      return getProperty().getCode() + " - " + getFullName();
   }

   private String createFullName() {
      return parentAssignment.getFullName() + NAME_PATH_SEPARATOR + name;
   }
}
