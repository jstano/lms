package com.stano.planner.engine.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkContentLog {
   private int id;
   private Assignment job;
   private Property property;
   private Assignment assignment;
   private AssignmentShift assignmentShift;
   private PlanType planType;
   private LocalDate shiftDate;
   private double minShift;
   private double maxShift;
   private List<WorkContentLogArray> workContentLogArrays = new ArrayList<>();
   private List<WorkContentLogDetail> workContentLogDetails = new ArrayList<>();

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public Assignment getJob() {
      return job;
   }

   public void setJob(Assignment job) {
      this.job = job;
   }

   public Property getProperty() {
      return property;
   }

   public void setProperty(Property property) {
      this.property = property;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public void setAssignment(Assignment assignment) {
      this.assignment = assignment;
   }

   public AssignmentShift getAssignmentShift() {
      return assignmentShift;
   }

   public void setAssignmentShift(AssignmentShift assignmentShift) {
      this.assignmentShift = assignmentShift;
   }

   public PlanType getPlanType() {
      return planType;
   }

   public void setPlanType(PlanType planType) {
      this.planType = planType;
   }

   public LocalDate getShiftDate() {
      return shiftDate;
   }

   public void setShiftDate(LocalDate shiftDate) {
      this.shiftDate = shiftDate;
   }

   public double getMinShift() {
      return minShift;
   }

   public void setMinShift(double minShift) {
      this.minShift = minShift;
   }

   public double getMaxShift() {
      return maxShift;
   }

   public void setMaxShift(double maxShift) {
      this.maxShift = maxShift;
   }

   public List<WorkContentLogArray> getWorkContentLogArrays() {
      return workContentLogArrays;
   }

   public void setWorkContentLogArrays(List<WorkContentLogArray> workContentLogArrays) {
      this.workContentLogArrays = workContentLogArrays;
   }

   public List<WorkContentLogDetail> getWorkContentLogDetails() {
      return workContentLogDetails;
   }

   public void setWorkContentLogDetails(List<WorkContentLogDetail> workContentLogDetails) {
      this.workContentLogDetails = workContentLogDetails;
   }
}
