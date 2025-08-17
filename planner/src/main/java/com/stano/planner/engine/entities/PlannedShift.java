package com.stano.planner.engine.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PlannedShift {
   private int id;
   private Assignment job;
   private Property property;
   private PlanType shiftType;
   private LocalDate shiftDate;
   private LocalDate dateShiftGeneratedFrom;
   private LocalDateTime startDateTime;
   private LocalDateTime endDateTime;
   private ShiftCategory shiftCategory;
   private double duration;
   private ShiftSource source;
   private Assignment assignment;
   private WorkContentLog workContentLog;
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

   public Property getProperty() {
      return property;
   }

   public void setProperty(Property property) {
      this.property = property;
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

   public LocalDate getDateShiftGeneratedFrom() {
      return dateShiftGeneratedFrom;
   }

   public void setDateShiftGeneratedFrom(LocalDate dateShiftGeneratedFrom) {
      this.dateShiftGeneratedFrom = dateShiftGeneratedFrom;
   }

   public LocalDateTime getStartDateTime() {
      return startDateTime;
   }

   public void setStartDateTime(LocalDateTime startDateTime) {
      this.startDateTime = startDateTime;
   }

   public LocalDateTime getEndDateTime() {
      return endDateTime;
   }

   public void setEndDateTime(LocalDateTime endDateTime) {
      this.endDateTime = endDateTime;
   }

   public ShiftCategory getShiftCategory() {
      return shiftCategory;
   }

   public void setShiftCategory(ShiftCategory shiftCategory) {
      this.shiftCategory = shiftCategory;
   }

   public double getDuration() {
      return duration;
   }

   public void setDuration(double duration) {
      this.duration = duration;
   }

   public ShiftSource getSource() {
      return source;
   }

   public void setSource(ShiftSource source) {
      this.source = source;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public void setAssignment(Assignment assignment) {
      this.assignment = assignment;
   }
}
