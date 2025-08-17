package com.stano.planner.engine.entities;

import java.time.LocalDateTime;

public class EmployeeShiftRequest {
   private int id;
   private Employee requestedBy;
   private LocalDateTime enteredOn;
   private EmployeeShift giveAwayShift;
   private PlannedShift plannedShift;
//   private ShiftChangeReason changeReason;
   private String employeeComments;
//   private TimeOffStatus status;
   private LocalDateTime statusChangedOn;
   private LocalDateTime acknowledgedOn;
   private String managerComments;
   private boolean emailSent;
   private Double hoursTardy;
   private LocalDateTime emailSentOn;
   private boolean autoApprove;
   private LocalDateTime expiresOn;
//   private ShiftChangeReason originalChangeReason;
//   private List<EmployeeShiftRequestDetail> employeeShiftRequestDetails = new ArrayList<EmployeeShiftRequestDetail>();

   public int getId() {
      return id;
   }

   public Employee getRequestedBy() {
      return requestedBy;
   }

   public LocalDateTime getEnteredOn() {
      return enteredOn;
   }

   public EmployeeShift getGiveAwayShift() {
      return giveAwayShift;
   }

   public PlannedShift getPlannedShift() {
      return plannedShift;
   }

   public String getEmployeeComments() {
      return employeeComments;
   }

   public LocalDateTime getStatusChangedOn() {
      return statusChangedOn;
   }

   public LocalDateTime getAcknowledgedOn() {
      return acknowledgedOn;
   }

   public String getManagerComments() {
      return managerComments;
   }

   public boolean isEmailSent() {
      return emailSent;
   }

   public Double getHoursTardy() {
      return hoursTardy;
   }

   public LocalDateTime getEmailSentOn() {
      return emailSentOn;
   }

   public boolean isAutoApprove() {
      return autoApprove;
   }

   public LocalDateTime getExpiresOn() {
      return expiresOn;
   }
}
