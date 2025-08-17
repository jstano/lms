package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import org.joda.time.LocalDate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class JobData {

   private final Assignment job;

   private final HoursByDate projectedHours = new HoursByDate();
   private final HoursByDate scheduledHours = new HoursByDate();

   private final List<PlannedShift> plannedShifts = new ArrayList<PlannedShift>();

   private double balanceFactor = 1.0;
   private int balanceLevel;
   private double averageShiftLength;

   private PreScheduleParameters preScheduleParameters;

   public JobData(Assignment job) {

      this.job = job;
   }

   public Assignment getJob() {

      return job;
   }

   public HoursByDate getProjectedHours() {

      return projectedHours;
   }

   public HoursByDate getScheduledHours() {

      return scheduledHours;
   }

   public List<PlannedShift> getPlannedShifts() {

      return plannedShifts;
   }

   public List<PlannedShift> getPlannedShiftsForDate(LocalDate shiftDate) {

      List<PlannedShift> plannedShiftsForDate = new ArrayList<PlannedShift>();

      for (PlannedShift plannedShift : plannedShifts) {

         if (plannedShift.getShiftDate().equals(shiftDate)) {
            plannedShiftsForDate.add(plannedShift);
         }
      }

      Collections.sort(plannedShiftsForDate, new Comparator<PlannedShift>() {
         @Override
         public int compare(PlannedShift plannedShift1, PlannedShift plannedShift2) {

            return plannedShift1.getStartDateTime().compareTo(plannedShift2.getStartDateTime());
         }
      });

      return plannedShiftsForDate;
   }

   public void removePlannedShift(PlannedShift plannedShift) {

      plannedShifts.remove(plannedShift);
   }

   public boolean willScheduledHoursExceedProjectedHours(LocalDate date, double additionalHours) {

      double scheduledHoursForDate = scheduledHours.getHoursForDate(date);
      double projectedHoursForDate = projectedHours.getHoursForDate(date);

      if (scheduledHoursForDate + additionalHours > projectedHoursForDate) {
         return true;
      }

      return false;
   }

   public boolean hasExceededProjectedHours(LocalDate shiftDate) {

      return scheduledHours.getHoursForDate(shiftDate) >= projectedHours.getHoursForDate(shiftDate);
   }

   public double getAverageShiftLength() {

      if (averageShiftLength <= 0.0) {
         if (!plannedShifts.isEmpty()) {
            double shiftLength = 0.0;

            for (PlannedShift plannedShift : plannedShifts) {

               shiftLength += plannedShift.getDuration();
            }

            averageShiftLength = shiftLength / (double)plannedShifts.size();
         }
      }

      return averageShiftLength;
   }

   public int getBalanceLevel() {

      return balanceLevel;
   }

   public void incrementBalanceLevel() {

      balanceLevel++;
   }

   public void resetBalanceLevel() {

      balanceLevel = 0;
   }

   public double getBalanceFactor() {

      return balanceFactor;
   }

   public void setBalanceFactor(double balanceFactor) {

      this.balanceFactor = balanceFactor;
   }

   public PreScheduleParameters getPreScheduleParameters() {

      return preScheduleParameters;
   }

   public void setPreScheduleParameters(PreScheduleParameters preScheduleParameters) {

      this.preScheduleParameters = preScheduleParameters;
   }
}
