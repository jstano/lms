package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeJobChecker {

   public boolean employeeHasJob(EmployeeData employeeData, PlannedShift plannedShift, int jobLevel) {

      if (jobLevel < 0) {
         return employeeData.hasJobAtAnyLevel(plannedShift.getJob(), plannedShift.getShiftDate());
      }

      return employeeData.hasJobAtLevel(plannedShift.getJob(), jobLevel, plannedShift.getShiftDate());
   }
}
