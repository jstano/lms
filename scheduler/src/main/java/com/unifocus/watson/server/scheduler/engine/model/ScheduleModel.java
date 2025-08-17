package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.tbx.core.progress.Progress;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.Property;
import com.unifocus.watson.server.scheduler.engine.model.logging.JobScheduleLog;
import com.unifocus.watson.server.scheduler.engine.model.logging.PlannedShiftLog;
import org.joda.time.LocalDate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScheduleModel {

   private final Property property;
   private final DateRange dateRange;
   private final Progress progress;

   private final ShiftList newShiftList = new ShiftList();
   private final ShiftList oldShiftList = new ShiftList();

   private final Map<PlannedShift, EmployeeShift> clearedEmployeeShiftsMap = new HashMap<>();

   private final Map<JobData, JobScheduleLog> jobScheduleLogMap = new HashMap<JobData, JobScheduleLog>();

   private JobList jobList;
   private EmployeeList employeeList;

   private PlannedShiftLog currentPlannedShiftLog;

   public ScheduleModel(Property property, DateRange dateRange, Progress progress) {

      this.property = property;
      this.dateRange = dateRange;
      this.progress = progress;
   }

   public Property getProperty() {

      return property;
   }

   public DateRange getDateRange() {

      return dateRange;
   }

   public DateRange getWeekForDate(LocalDate date) {

      return property.getCurrentWeek().getDateRangeContainingDate(date);
   }

   public ShiftList getNewShiftList() {

      return newShiftList;
   }

   public ShiftList getOldShiftList() {

      return oldShiftList;
   }

   public Map<PlannedShift, EmployeeShift> getClearedEmployeeShiftsMap() {

      return clearedEmployeeShiftsMap;
   }

   public JobList getJobList() {

      return jobList;
   }

   public void setJobList(JobList jobList) {

      this.jobList = jobList;
   }

   public EmployeeList getEmployeeList() {

      return employeeList;
   }

   public void setEmployeeList(EmployeeList employeeList) {

      this.employeeList = employeeList;
   }

   public Progress getProgress() {

      return progress;
   }

   public List<JobScheduleLog> getJobScheduleLogs() {

      List<JobScheduleLog> jobScheduleLogs = new ArrayList<JobScheduleLog>(jobScheduleLogMap.values());

      Collections.sort(jobScheduleLogs, new Comparator<JobScheduleLog>() {
         @Override
         public int compare(JobScheduleLog jobScheduleLog1, JobScheduleLog jobScheduleLog2) {

            return jobScheduleLog1.getJobData().getJob().getFullName().compareToIgnoreCase(jobScheduleLog2.getJobData().getJob().getFullName());
         }
      });

      return jobScheduleLogs;
   }

   public JobScheduleLog getJobScheduleLog(JobData jobData) {

      JobScheduleLog jobScheduleLog = jobScheduleLogMap.get(jobData);

      if (jobScheduleLog == null) {
         jobScheduleLog = new JobScheduleLog(jobData);

         jobScheduleLogMap.put(jobData, jobScheduleLog);
      }

      return jobScheduleLog;
   }

   public JobScheduleLog getJobScheduleLog(Assignment job) {

      return getJobScheduleLog(jobList.getJobData(job));
   }

   public PlannedShiftLog getCurrentPlannedShiftLog() {

      return currentPlannedShiftLog;
   }

   public void setCurrentPlannedShiftLog(PlannedShiftLog currentPlannedShiftLog) {

      this.currentPlannedShiftLog = currentPlannedShiftLog;
   }
}
