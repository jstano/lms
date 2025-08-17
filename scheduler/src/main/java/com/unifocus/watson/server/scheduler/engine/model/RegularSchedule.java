package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.tbx.core.DayOfWeek;
import com.unifocus.tbx.core.datetimerange.DateTimeRange;
import com.unifocus.tbx.core.timerange.TimeRange;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeJobStatus;
import com.unifocus.watson.server.hibernate.entity.EmployeeRegularPeriod;
import org.joda.time.LocalDate;

public class RegularSchedule {

   private final EmployeeData employeeData;
   private final Assignment job;
   private final Assignment assignment;
   private final DayOfWeek dayOfWeek;
   private final TimeRange timeRange;
   private final double duration;

   public RegularSchedule(EmployeeData employeeData, EmployeeRegularPeriod employeeRegularPeriod) {

      this.employeeData = employeeData;

      job = employeeRegularPeriod.getJob();
      assignment = employeeRegularPeriod.getAssignment();
      dayOfWeek = employeeRegularPeriod.getDayOfWeek();
      timeRange = TimeRange.of(employeeRegularPeriod.getStartTime(), employeeRegularPeriod.getEndTime());
      duration = employeeRegularPeriod.getDuration();
   }

   public EmployeeData getEmployeeData() {

      return employeeData;
   }

   public Employee getEmployee() {

      return employeeData.getEmployee();
   }

   public Assignment getJob(LocalDate shiftDate) {

      Assignment tempJob = job;

      if (tempJob == null) {

         EmployeeJobStatus employeeJobStatus = employeeData.getEmployee().getHomeEmployeeJobStatus(shiftDate);

         if (employeeJobStatus != null) {
            tempJob = employeeJobStatus.getJob();
         }
      }

      return tempJob;
   }

   public Assignment getAssignment() {

      return assignment;
   }

   public DayOfWeek getDayOfWeek() {

      return dayOfWeek;
   }

   public DateTimeRange getDateTimeRange(LocalDate shiftDate) {

      return DateTimeRange.fromTimeRangeOnDate(timeRange, shiftDate);
   }

   public double getDuration() {

      return duration;
   }
}
