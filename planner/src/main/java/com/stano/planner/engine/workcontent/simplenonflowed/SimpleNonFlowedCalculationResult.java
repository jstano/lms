package com.stano.planner.engine.workcontent.simplenonflowed;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.AssignmentShift;

import java.time.LocalDate;

public class SimpleNonFlowedCalculationResult {

   private int numberOfFullTimeShifts;  //includes break time
   private double remainingWorkHours; // includes break time
   private double workHoursToCoverBreaks;
   private Assignment job;
   private AssignmentShift assignmentShift;
   private LocalDate shiftDate;

   public LocalDate getShiftDate() {

      return shiftDate;
   }

   public void setShiftDate(LocalDate shiftDate) {

      this.shiftDate = shiftDate;
   }

   public AssignmentShift getAssignmentShift() {

      return assignmentShift;
   }

   public void setAssignmentShift(AssignmentShift assignmentShift) {

      this.assignmentShift = assignmentShift;
   }

   public Assignment getJob() {

      return job;
   }

   public void setJob(Assignment job) {

      this.job = job;
   }

   public int getNumberOfFullTimeShifts() {

      return numberOfFullTimeShifts;
   }

   public void setNumberOfFullTimeShifts(int numberOfFullTimeShifts) {

      this.numberOfFullTimeShifts = numberOfFullTimeShifts;
   }

   public double getRemainingWorkHours() {

      return remainingWorkHours;
   }

   public void setRemainingWorkHours(double remainingWorkHours) {

      this.remainingWorkHours = remainingWorkHours;
   }

   public double getWorkHoursToCoverBreaks() {

      return workHoursToCoverBreaks;
   }

   public void setWorkHoursToCoverBreaks(double workHoursToCoverBreaks) {

      this.workHoursToCoverBreaks = workHoursToCoverBreaks;
   }
}
