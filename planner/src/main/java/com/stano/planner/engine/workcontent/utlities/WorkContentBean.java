package com.stano.planner.engine.workcontent.utlities;

import com.stano.planner.engine.entities.AssignmentShift;

import java.time.LocalDateTime;

public class WorkContentBean {

   private AssignmentShift shift;
   private LocalDateTime earliestStartDateTime;
   private LocalDateTime latestStartDateTime;
   private LocalDateTime latestEndDateTime;
   private LocalDateTime calculatedStartDateTime;
   private LocalDateTime calculatedEndDateTime;
   private Double calculatedHours = 0.0;

   public AssignmentShift getShift() {

      return shift;
   }

   public void setShift(AssignmentShift shift) {

      this.shift = shift;
   }

   public LocalDateTime getEarliestStartDateTime() {

      return earliestStartDateTime;
   }

   public void setEarliestStartDateTime(LocalDateTime earliestStartDateTime) {

      this.earliestStartDateTime = earliestStartDateTime;
   }

   public LocalDateTime getLatestStartDateTime() {

      return latestStartDateTime;
   }

   public void setLatestStartDateTime(LocalDateTime latestStartDateTime) {

      this.latestStartDateTime = latestStartDateTime;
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
}
