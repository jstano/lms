package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeJobStatus;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.autosched.AvailPeriod;
import org.joda.time.DateTimeConstants;
import org.joda.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeeData {

   private final Employee employee;
   private final ScheduleCalcDataSet dataSet;
   private final int weight;
   private final int random;

   private final Map<JobData, WeeklyAvailableHours> weeklyAvailableHoursMap = new HashMap<JobData, WeeklyAvailableHours>();

   private double preScheduleCheckOvertime;

   public EmployeeData(Employee employee, ScheduleCalcDataSet dataSet, int random) {

      this.employee = employee;
      this.dataSet = dataSet;
      this.weight = DateTimeConstants.MINUTES_PER_DAY * DateTimeConstants.DAYS_PER_WEEK;
      this.random = random;
   }

   public Employee getEmployee() {

      return employee;
   }

   public ScheduleCalcDataSet getDataSet() {

      return dataSet;
   }

   public int getWeight() {

      return weight;
   }

   public int getRandom() {

      return random;
   }

   public WeeklyAvailableHours getWeeklyAvailableHours(JobData jobData) {

      WeeklyAvailableHours weeklyAvailableHours = weeklyAvailableHoursMap.get(jobData);

      if (weeklyAvailableHours == null) {
         weeklyAvailableHours = new WeeklyAvailableHours(this, jobData);

         weeklyAvailableHoursMap.put(jobData, weeklyAvailableHours);
      }

      return weeklyAvailableHours;
   }

   public void addEmployeeShift(EmployeeShift employeeShift) {

      dataSet.addShift(employeeShift);
   }

   public void removeEmployeeShift(EmployeeShift employeeShift) {

      dataSet.removeShift(employeeShift);
   }

   public boolean hasJobAtAnyLevel(Assignment job, LocalDate date) {

      EmployeeJobStatus employeeJobStatus = employee.getEmployeeJobStatus(job, date);

      if (employeeJobStatus != null) {
         return !employeeJobStatus.isSubOnly();
      }

      return false;
   }

   public boolean hasJobAtLevel(Assignment job, int jobLevel, LocalDate date) {

      List<EmployeeJobStatus> employeeJobStatuses = employee.getEmployeeJobStatuses(date);

      if (employeeJobStatuses.isEmpty()) {
         return false;
      }

      for (EmployeeJobStatus employeeJobStatus : employeeJobStatuses) {

         if (employeeJobStatus.getJob().getID() == job.getID() && employeeJobStatus.getScheduleOrder() == jobLevel) {
            return !employeeJobStatus.isSubOnly();
         }
      }

      return false;
   }

   public double getMinHoursOff(Assignment assignment) {

      Double minHoursOff = employee.getMinHoursOff();

      Assignment currentAssignment = assignment;

      while (currentAssignment != null && minHoursOff == null) {

         minHoursOff = currentAssignment.getMinHoursOff();

         currentAssignment = currentAssignment.getParentAssignment();
      }

      return minHoursOff == null ? 0.0 : minHoursOff;
   }

   public int getMinDaysOff(Assignment assignment) {

      Integer minDaysOff = employee.getMinDaysOff();

      Assignment currentAssignment = assignment;

      while (currentAssignment != null && minDaysOff == null) {

         minDaysOff = currentAssignment.getMinDaysOff();

         currentAssignment = currentAssignment.getParentAssignment();
      }

      return minDaysOff == null ? 0 : minDaysOff;
   }

   public double getEffectiveAvailableHoursForDate(LocalDate date) {

      double availableHoursForDay = DateTimeConstants.HOURS_PER_DAY;

      // reduce the hours based on the employee's availability for the date
      for (AvailPeriod availPeriod : dataSet.getAvailability().getAvailPeriodsRequiredOffOnly()) {

         if (availPeriod.getStartDateTime().toLocalDate().equals(date)) {
            availableHoursForDay -= availPeriod.getDuration();
         }
      }

      return availableHoursForDay;
   }

   public double getPreScheduleCheckOvertime() {

      return preScheduleCheckOvertime;
   }

   public void storePreScheduleCheckOvertime(DateRange dateRange) {
      preScheduleCheckOvertime = dataSet.getOvertimeForDateRange(dateRange);
   }
}
