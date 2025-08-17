package com.stano.planner.engine.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class WorkContent {
   private int id;
   private Assignment job;
   private Assignment assignment;
   private Property property;
   private WorkContentType workContentType;
   private PlanType shiftType;
   private LocalDate shiftDate;
   private LocalDateTime earliestStartDateTime;
   private LocalDateTime preferredStartDateTime;
   private LocalDateTime latestEndDateTime;
   private LocalDateTime calculatedStartDateTime;
   private LocalDateTime calculatedEndDateTime;
   private Double calculatedHours;
   private Double adjustedHours;
   private boolean locked;
   private String description;
   private Integer minNumberEmployees;
   private Integer minSkillLevel;
   private LocalDateTime distributedToDateTime;
   private WorkContentLog workContentLog;
   private List<WorkContentDetail> workContentDetails = new ArrayList<WorkContentDetail>();
   private List<PlannedShiftWorkContent> plannedShiftWorkContents = new ArrayList<>();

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

   public Assignment getAssignment() {
      return assignment;
   }

   public void setAssignment(Assignment assignment) {
      this.assignment = assignment;
   }

   public Property getProperty() {
      return property;
   }

   public void setProperty(Property property) {
      this.property = property;
   }

   public WorkContentType getWorkContentType() {
      return workContentType;
   }

   public void setWorkContentType(WorkContentType workContentType) {
      this.workContentType = workContentType;
   }

   public PlanType getShiftType() {
      return shiftType;
   }

   public void setShiftType(PlanType shiftType) {
      this.shiftType = shiftType;
   }

   public LocalDate getShiftDate() {
      return shiftDate;
   }

   public void setShiftDate(LocalDate shiftDate) {
      this.shiftDate = shiftDate;
   }

   public LocalDateTime getEarliestStartDateTime() {
      return earliestStartDateTime;
   }

   public void setEarliestStartDateTime(LocalDateTime earliestStartDateTime) {
      this.earliestStartDateTime = earliestStartDateTime;
   }

   public LocalDateTime getPreferredStartDateTime() {
      return preferredStartDateTime;
   }

   public void setPreferredStartDateTime(LocalDateTime preferredStartDateTime) {
      this.preferredStartDateTime = preferredStartDateTime;
   }

   public LocalDateTime getLatestEndDateTime() {
      return latestEndDateTime;
   }

   public void setLatestEndDateTime(LocalDateTime latestEndDateTime) {
      this.latestEndDateTime = latestEndDateTime;
   }

   public LocalDateTime getCalculatedStartDateTime() {
      return calculatedStartDateTime;
   }

   public void setCalculatedStartDateTime(LocalDateTime calculatedStartDateTime) {
      this.calculatedStartDateTime = calculatedStartDateTime;
   }

   public LocalDateTime getCalculatedEndDateTime() {
      return calculatedEndDateTime;
   }

   public void setCalculatedEndDateTime(LocalDateTime calculatedEndDateTime) {
      this.calculatedEndDateTime = calculatedEndDateTime;
   }

   public Double getCalculatedHours() {
      return calculatedHours;
   }

   public void setCalculatedHours(Double calculatedHours) {
      this.calculatedHours = calculatedHours;
   }

   public Double getAdjustedHours() {
      return adjustedHours;
   }

   public void setAdjustedHours(Double adjustedHours) {
      this.adjustedHours = adjustedHours;
   }

   public boolean isLocked() {
      return locked;
   }

   public void setLocked(boolean locked) {
      this.locked = locked;
   }

   public String getDescription() {
      return description;
   }

   public void setDescription(String description) {
      this.description = description;
   }

   public Integer getMinNumberEmployees() {
      return minNumberEmployees;
   }

   public void setMinNumberEmployees(Integer minNumberEmployees) {
      this.minNumberEmployees = minNumberEmployees;
   }

   public Integer getMinSkillLevel() {
      return minSkillLevel;
   }

   public void setMinSkillLevel(Integer minSkillLevel) {
      this.minSkillLevel = minSkillLevel;
   }

   public LocalDateTime getDistributedToDateTime() {
      return distributedToDateTime;
   }

   public void setDistributedToDateTime(LocalDateTime distributedToDateTime) {
      this.distributedToDateTime = distributedToDateTime;
   }

   public WorkContentLog getWorkContentLog() {
      return workContentLog;
   }

   public void setWorkContentLog(WorkContentLog workContentLog) {
      this.workContentLog = workContentLog;
   }

   public void setAssignmentAndJob(Assignment assignment) {
      this.job = assignment.getJob();
      this.assignment = assignment.isAssignment() ? assignment : null;
      this.property = job == null ? null : job.getProperty();
   }
}
