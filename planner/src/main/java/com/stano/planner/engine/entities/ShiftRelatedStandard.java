package com.stano.planner.engine.entities;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ShiftRelatedStandard {
   private int id;
   private Assignment assignment;
   private StandardSet standardSet;
   private AssignmentShift assignmentShift;
   private KBI kbi;
   private WorkType workType;
   private Units units;
   private DistributionMethod distributionMethod;
   private NonFlowedDistributionMethod nonFlowedDistributionMethod;
   private FlowPlan flowPlan;
   private boolean ignoreRetention;
   private LocalTime earliestWorkStartTime;
   private LocalTime latestWorkEndTime;
   private String name;
   private int suppressValue;
   private List<ShiftRelatedRange> shiftRelatedRanges = new ArrayList<ShiftRelatedRange>();
   private List<TaskStandardDetail> taskStandardDetails = new ArrayList<TaskStandardDetail>();

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public void setAssignment(Assignment assignment) {
      this.assignment = assignment;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   public void setStandardSet(StandardSet standardSet) {
      this.standardSet = standardSet;
   }

   public AssignmentShift getAssignmentShift() {
      return assignmentShift;
   }

   public void setAssignmentShift(AssignmentShift assignmentShift) {
      this.assignmentShift = assignmentShift;
   }

   public KBI getKbi() {
      return kbi;
   }

   public void setKbi(KBI kbi) {
      this.kbi = kbi;
   }

   public WorkType getWorkType() {
      return workType;
   }

   public void setWorkType(WorkType workType) {
      this.workType = workType;
   }

   public Units getUnits() {
      return units;
   }

   public void setUnits(Units units) {
      this.units = units;
   }

   public DistributionMethod getDistributionMethod() {
      return distributionMethod;
   }

   public void setDistributionMethod(DistributionMethod distributionMethod) {
      this.distributionMethod = distributionMethod;
   }

   public NonFlowedDistributionMethod getNonFlowedDistributionMethod() {
      return nonFlowedDistributionMethod;
   }

   public void setNonFlowedDistributionMethod(NonFlowedDistributionMethod nonFlowedDistributionMethod) {
      this.nonFlowedDistributionMethod = nonFlowedDistributionMethod;
   }

   public FlowPlan getFlowPlan() {
      return flowPlan;
   }

   public void setFlowPlan(FlowPlan flowPlan) {
      this.flowPlan = flowPlan;
   }

   public boolean isIgnoreRetention() {
      return ignoreRetention;
   }

   public void setIgnoreRetention(boolean ignoreRetention) {
      this.ignoreRetention = ignoreRetention;
   }

   public LocalTime getEarliestWorkStartTime() {
      return earliestWorkStartTime;
   }

   public void setEarliestWorkStartTime(LocalTime earliestWorkStartTime) {
      this.earliestWorkStartTime = earliestWorkStartTime;
   }

   public LocalTime getLatestWorkEndTime() {
      return latestWorkEndTime;
   }

   public void setLatestWorkEndTime(LocalTime latestWorkEndTime) {
      this.latestWorkEndTime = latestWorkEndTime;
   }

   public String getName() {
      return name;
   }

   public void setName(String name) {
      this.name = name;
   }

   public int getSuppressValue() {
      return suppressValue;
   }

   public void setSuppressValue(int suppressValue) {
      this.suppressValue = suppressValue;
   }

   public List<ShiftRelatedRange> getShiftRelatedRanges() {
      return shiftRelatedRanges;
   }

   public void setShiftRelatedRanges(List<ShiftRelatedRange> shiftRelatedRanges) {
      this.shiftRelatedRanges = shiftRelatedRanges;
   }

   public List<TaskStandardDetail> getTaskStandardDetails() {
      return taskStandardDetails;
   }

   public void setTaskStandardDetails(List<TaskStandardDetail> taskStandardDetails) {
      this.taskStandardDetails = taskStandardDetails;
   }
}
