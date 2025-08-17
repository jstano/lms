package com.unifocus.watson.server.scheduler.engine.model.logging;

import com.unifocus.watson.server.scheduler.engine.process.variable.filters.EmployeeFilter;

import java.util.ArrayList;
import java.util.List;

public class ScheduleLog {

   private final EmployeeFilter employeeFilter;
   private final List<PlannedShiftLog> plannedShiftLogs = new ArrayList<PlannedShiftLog>();

   public ScheduleLog(EmployeeFilter employeeFilter) {

      this.employeeFilter = employeeFilter;
   }

   public EmployeeFilter getEmployeeFilter() {

      return employeeFilter;
   }

   public void addPlannedShiftLog(PlannedShiftLog plannedShiftLog) {

      plannedShiftLogs.add(plannedShiftLog);
   }

   public PlannedShiftLog getCurrentPlannedShiftLog() {

      if (!plannedShiftLogs.isEmpty()) {
         return plannedShiftLogs.get(plannedShiftLogs.size() - 1);
      }

      throw new IllegalStateException("The getCurrentPlannedShiftLog method cannot be called if the plannedShiftLogs list is empty");
   }

   public List<PlannedShiftLog> getPlannedShiftLogs() {

      return plannedShiftLogs;
   }
}
