package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.tbx.core.DayOfWeek;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeRegularPeriod;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeCertificationsChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeJobStatusChecker;
import com.unifocus.watson.server.scheduler.engine.process.regularschedules.EmployeeRegularPeriodComparator;
import org.joda.time.LocalDate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RegularSchedules {

   private EmployeeJobStatusChecker employeeJobStatusChecker = new EmployeeJobStatusChecker();

   private final List<RegularSchedule> regularSchedules = new ArrayList<RegularSchedule>();

   public RegularSchedules(ScheduleModel scheduleModel, List<EmployeeRegularPeriod> employeeRegularPeriods) {

      EmployeeList employeeList = scheduleModel.getEmployeeList();

      for (EmployeeRegularPeriod employeeRegularPeriod : employeeRegularPeriods) {

         EmployeeData employeeData = employeeList.getEmployeeData(employeeRegularPeriod.getEmployee());

         if (employeeData != null) {
            regularSchedules.add(new RegularSchedule(employeeData,
                                                     employeeRegularPeriod));
         }
      }
   }

   public List<RegularSchedule> getRegularSchedulesForJobAndDate(JobData jobData, LocalDate shiftDate) {

      List<RegularSchedule> regularSchedulesForJobAndDate = new ArrayList<RegularSchedule>();

      for (RegularSchedule regularSchedule : regularSchedules) {

         if (regularScheduleMatches(regularSchedule, jobData.getJob(), shiftDate)) {
            regularSchedulesForJobAndDate.add(regularSchedule);
         }
      }

      sortRegularSchedulesBySeniority(jobData,
                                      shiftDate,
                                      regularSchedulesForJobAndDate);

      return regularSchedulesForJobAndDate;
   }

   private boolean regularScheduleMatches(RegularSchedule regularSchedule, Assignment job, LocalDate shiftDate) {

      if (!regularScheduleDayOfWeekMatches(regularSchedule, shiftDate)) {
         return false;
      }

      if (!regularScheduleJobMatches(regularSchedule, job, shiftDate)) {
         return false;
      }

      return canEmployeeWorkJobOnDate(regularSchedule.getEmployee(), job, shiftDate);
   }

   private boolean regularScheduleDayOfWeekMatches(RegularSchedule regularSchedule, LocalDate shiftDate) {

      DayOfWeek regularScheduleDayOfWeek = regularSchedule.getDayOfWeek();

      return regularScheduleDayOfWeek == DayOfWeek.fromLocalDate(shiftDate);
   }

   private boolean regularScheduleJobMatches(RegularSchedule regularSchedule, Assignment job, LocalDate shiftDate) {

      Assignment regularScheduleJob = regularSchedule.getJob(shiftDate);

      return regularScheduleJob.getID() == job.getID();
   }

   private boolean canEmployeeWorkJobOnDate(Employee employee, Assignment job, LocalDate shiftDate) {

      return employeeJobStatusChecker.canEmployeeWorkJobOnDate(employee, job, shiftDate);
   }

   private void sortRegularSchedulesBySeniority(JobData jobData,
                                                LocalDate shiftDate,
                                                List<RegularSchedule> regularSchedulesForJobAndDate) {

      Collections.sort(regularSchedulesForJobAndDate,
                       new EmployeeRegularPeriodComparator(jobData, shiftDate));
   }
}
