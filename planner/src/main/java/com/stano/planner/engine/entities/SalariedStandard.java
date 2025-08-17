package com.stano.planner.engine.entities;

public class SalariedStandard {
   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private AssignmentShift assignmentShift;
   private SalaryMode salaryMode;
   private Double hoursPerWeek;
   private Double vacationHoursPerYear;
   private Double hoursPerYear;

   public int getId() {
      return id;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public AssignmentShift getAssignmentShift() {
      return assignmentShift;
   }

   public SalaryMode getSalaryMode() {
      return salaryMode;
   }

   public Double getHoursPerWeek() {
      return hoursPerWeek;
   }

   public Double getVacationHoursPerYear() {
      return vacationHoursPerYear;
   }

   public Double getHoursPerYear() {
      return hoursPerYear;
   }
}
