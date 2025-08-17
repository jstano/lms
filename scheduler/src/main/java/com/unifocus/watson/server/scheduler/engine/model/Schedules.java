package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.tbx.core.DateUtil;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.EmployeeTimeOff;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import org.joda.time.LocalDate;

import java.util.List;

public class Schedules {

   private final List<EmployeeShift> employeeShifts;
   private final List<EmployeeTimeOff> employeeTimeOffList;

   public Schedules(ScheduleCalcDataSet scheduleCalcDataSet) {

      employeeShifts = scheduleCalcDataSet.getShifts();
      employeeTimeOffList = scheduleCalcDataSet.getTimeOffRequests();
   }

   public Schedules(List<EmployeeShift> employeeShifts, List<EmployeeTimeOff> employeeTimeOffList) {
      this.employeeShifts = employeeShifts;
      this.employeeTimeOffList = employeeTimeOffList;
   }

   public int determineConsecutiveDaysPriorDates(LocalDate date, int minDaysOff) {

      int consecutiveDays = 0;
      int priorDays = 0;

      while (consecutiveDays == 0 && priorDays < minDaysOff) {
         consecutiveDays = getConsecutiveDaysScheduledBeforeDate(date.minusDays(priorDays++));
      }

      return consecutiveDays;
   }

   public int determineConsecutiveDaysFutureDates(LocalDate date, int minDaysOff) {

      int consecutiveDays = 0;
      int futureDays = 0;

      while (consecutiveDays == 0 && futureDays < minDaysOff) {
         consecutiveDays = getConsecutiveDaysScheduledAfterDate(date.plusDays(futureDays++));
      }

      return consecutiveDays;
   }

   private int getConsecutiveDaysScheduledBeforeDate(LocalDate date) {

      LocalDate priorDate = date.minusDays(1);

      while (hasShiftOnDate(priorDate)) {

         priorDate = priorDate.minusDays(1);
      }

      return DateUtil.daysBetween(priorDate, date.minusDays(1));
   }

   private int getConsecutiveDaysScheduledAfterDate(LocalDate date) {

      LocalDate nextDate = date.plusDays(1);

      while (hasShiftOnDate(nextDate)) {

         nextDate = nextDate.plusDays(1);
      }

      return DateUtil.daysBetween(date.plusDays(1), nextDate);
   }

   public boolean hasShiftOnDate(LocalDate shiftDate) {

      for (EmployeeShift employeeShift : employeeShifts) {

         if (employeeShift.getShiftDate().equals(shiftDate)) {
            return true;
         }
      }

      return false;
   }

   public EmployeeShift findFirstShiftOnDate(LocalDate shiftDate) {

      EmployeeShift firstShift = null;

      for (EmployeeShift employeeShift : employeeShifts) {

         if (employeeShift.getShiftDate().equals(shiftDate)) {

            if (firstShift == null || employeeShift.getStartDateTime().isBefore(firstShift.getStartDateTime())) {
               firstShift = employeeShift;
            }
         }
      }

      return firstShift;
   }

   public EmployeeShift findLastShiftOnDate(LocalDate shiftDate) {

      EmployeeShift lastShiftOnDate = null;

      for (EmployeeShift employeeShift : employeeShifts) {

         if (employeeShift.getShiftDate().equals(shiftDate)) {

            if (lastShiftOnDate == null || employeeShift.getStartDateTime().isAfter(lastShiftOnDate.getStartDateTime())) {

               lastShiftOnDate = employeeShift;
            }
         }
      }

      return lastShiftOnDate;
   }

   public boolean hasTimeOffOnDate(LocalDate shiftDate) {

      for (EmployeeTimeOff employeeTimeOff : employeeTimeOffList) {

         if (employeeTimeOff.toDateRange().containsDate(shiftDate)) {
            return true;
         }
      }

      return false;
   }

   public int getNumberOfPriorDaysOff(LocalDate shiftDate) {

      LocalDate lastScheduledDate = getLastScheduledDate(shiftDate, null);

      lastScheduledDate = getLastTimeOffDate(shiftDate, lastScheduledDate);

      if (lastScheduledDate != null) {
         return DateUtil.daysBetween(lastScheduledDate, shiftDate) - 1;
      }

      return 0;
   }

   public boolean hasShiftWithJobOnDate(Assignment job, LocalDate date) {

      for (EmployeeShift employeeShift : employeeShifts) {

         if (employeeShift.getShiftDate().equals(date) && employeeShift.getJob().getID() == job.getID()) {
            return true;
         }
      }

      return false;
   }

   public boolean hasShiftWithAssignmentOnDate(Assignment assignment, LocalDate date) {

      for (EmployeeShift employeeShift : employeeShifts) {

         LocalDate shiftDate = employeeShift.getShiftDate();
         Assignment shiftAssignment = employeeShift.getAssignment();

         if (shiftDate.equals(date) && shiftAssignment != null && shiftAssignment.getID() == assignment.getID()) {
            return true;
         }
      }

      return false;
   }

   private LocalDate getLastScheduledDate(LocalDate shiftDate, LocalDate lastScheduledDate) {

      for (EmployeeShift employeeShift : employeeShifts) {

         if (employeeShift.getShiftDate().isBefore(shiftDate)) {

            lastScheduledDate = maxDate(lastScheduledDate, employeeShift.getShiftDate());
         }
      }

      return lastScheduledDate;
   }

   private LocalDate getLastTimeOffDate(LocalDate shiftDate, LocalDate lastScheduledDate) {

      for (EmployeeTimeOff employeeTimeOff : employeeTimeOffList) {

         LocalDate timeOffStartDate = employeeTimeOff.getStartDateTime().toLocalDate();
         LocalDate timeOffEndDate = employeeTimeOff.getEndDateTime().toLocalDate();

         if (timeOffEndDate.isBefore(shiftDate)) {

            lastScheduledDate = maxDate(lastScheduledDate, timeOffEndDate);
         }
         else if (timeOffStartDate.isBefore(shiftDate)) {

            lastScheduledDate = shiftDate.minusDays(1);
         }
      }

      return lastScheduledDate;
   }

   private LocalDate maxDate(LocalDate lastScheduledDate, LocalDate date) {

      if (lastScheduledDate == null) {
         return date;
      }

      if (date.isAfter(lastScheduledDate)) {
         return date;
      }

      return lastScheduledDate;
   }
}
