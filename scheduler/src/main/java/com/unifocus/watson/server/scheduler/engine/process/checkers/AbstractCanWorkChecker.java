package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.logging.PlannedShiftLog;

public abstract class AbstractCanWorkChecker implements CanWorkChecker {

   protected void setNotesForEmployee(ScheduleModel scheduleModel, EmployeeData employeeData, String notes) {

      PlannedShiftLog plannedShiftLog = scheduleModel.getCurrentPlannedShiftLog();

      if (plannedShiftLog != null) {
         plannedShiftLog.getEmployeesWithConflicts().setNotesForEmployee(employeeData, notes);
      }
   }
}
