package com.unifocus.watson.server.scheduler.engine.process.variable.filters;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeJobChecker;

public class JobLevelEmployeeFilter implements EmployeeFilter {

   private EmployeeJobChecker employeeJobChecker = new EmployeeJobChecker();

   private final int jobLevel;

   public JobLevelEmployeeFilter(int jobLevel) {

      this.jobLevel = jobLevel;
   }

   @Override
   public String getName() {

      return "Default";
   }

   @Override
   public boolean includeEmployee(ScheduleModel scheduleModel, EmployeeData employeeData, PlannedShift plannedShift) {

      return employeeJobChecker.employeeHasJob(employeeData,
                                               plannedShift,
                                               jobLevel);
   }
}
