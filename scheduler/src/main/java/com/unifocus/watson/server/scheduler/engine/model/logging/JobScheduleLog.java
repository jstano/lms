package com.unifocus.watson.server.scheduler.engine.model.logging;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.EmployeeFilter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JobScheduleLog {

   private final JobData jobData;
   private final List<EmployeeFilter> employeeFilters = new ArrayList<EmployeeFilter>();
   private final Map<EmployeeFilter, ScheduleLog> employeeFilterScheduleLogMap = new HashMap<EmployeeFilter, ScheduleLog>();

   public JobScheduleLog(JobData jobData) {

      this.jobData = jobData;
   }

   public JobData getJobData() {

      return jobData;
   }

   public ScheduleLog getScheduleLog(EmployeeFilter employeeFilter) {

      ScheduleLog scheduleLog = employeeFilterScheduleLogMap.get(employeeFilter);

      if (scheduleLog == null) {
         scheduleLog = new ScheduleLog(employeeFilter);

         employeeFilters.add(employeeFilter);
         employeeFilterScheduleLogMap.put(employeeFilter, scheduleLog);
      }

      return scheduleLog;
   }

   public List<EmployeeFilter> getEmployeeFilters() {

      return employeeFilters;
   }
}
