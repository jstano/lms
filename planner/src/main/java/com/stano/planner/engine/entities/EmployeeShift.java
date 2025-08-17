package com.stano.planner.engine.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class EmployeeShift {
   private int id;
   private Employee employee;
   private Assignment job;
   private Property property;
   private LocalDate shiftDate;
   private ShiftType shiftType;
   private ShiftCategory shiftCategory;
   private ShiftSource source;
   private LocalDateTime createdOnDT;
   private Assignment assignment;
   private double workedHours;
   private double adjHours;
   private double netHours;
   private double avgRate;
   private double netDollars;
   private double regHours;
   private double regRate;
   private double regDollars;
   private double autoOTHours;
   private double adjOTHours;
   private double otHours;
   private double otRate;
   private double otDollars;
   private double autoDTHours;
   private double adjDTHours;
   private double dtHours;
   private double dtRate;
   private double dtDollars;
   private LocalDateTime startDateTime;
   private LocalDateTime endDateTime;
   private LocalDateTime empApprovedDT;
   private LocalDateTime mgrApprovedDT;
   private PlannedShift plannedShift;
   private String notes;
   private int flags;
   private boolean overlap;

   public int getId() {
      return id;
   }

   public Employee getEmployee() {
      return employee;
   }

   public Assignment getJob() {
      return job;
   }

   public Property getProperty() {
      return property;
   }

   public LocalDate getShiftDate() {
      return shiftDate;
   }

   public ShiftType getShiftType() {
      return shiftType;
   }

   public ShiftCategory getShiftCategory() {
      return shiftCategory;
   }

   public ShiftSource getSource() {
      return source;
   }

   public LocalDateTime getCreatedOnDT() {
      return createdOnDT;
   }

   public Assignment getAssignment() {
      return assignment;
   }

   public double getWorkedHours() {
      return workedHours;
   }

   public double getAdjHours() {
      return adjHours;
   }

   public double getNetHours() {
      return netHours;
   }

   public double getAvgRate() {
      return avgRate;
   }

   public double getNetDollars() {
      return netDollars;
   }

   public double getRegHours() {
      return regHours;
   }

   public double getRegRate() {
      return regRate;
   }

   public double getRegDollars() {
      return regDollars;
   }

   public double getAutoOTHours() {
      return autoOTHours;
   }

   public double getAdjOTHours() {
      return adjOTHours;
   }

   public double getOtHours() {
      return otHours;
   }

   public double getOtRate() {
      return otRate;
   }

   public double getOtDollars() {
      return otDollars;
   }

   public double getAutoDTHours() {
      return autoDTHours;
   }

   public double getAdjDTHours() {
      return adjDTHours;
   }

   public double getDtHours() {
      return dtHours;
   }

   public double getDtRate() {
      return dtRate;
   }

   public double getDtDollars() {
      return dtDollars;
   }

   public LocalDateTime getStartDateTime() {
      return startDateTime;
   }

   public LocalDateTime getEndDateTime() {
      return endDateTime;
   }

   public LocalDateTime getEmpApprovedDT() {
      return empApprovedDT;
   }

   public LocalDateTime getMgrApprovedDT() {
      return mgrApprovedDT;
   }

   public PlannedShift getPlannedShift() {
      return plannedShift;
   }

   public String getNotes() {
      return notes;
   }

   public int getFlags() {
      return flags;
   }

   public boolean isOverlap() {
      return overlap;
   }
}
