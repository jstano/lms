package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeAssignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeAssignmentChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      boolean canWork = canEmployeeWorkAssignment(employeeData.getEmployee(), employeeShift.getAssignment());

      if (!canWork) {
         setNotesForEmployee(scheduleModel, employeeData, "Employee can't work the assignment for the planned shift");
      }

      return canWork;
   }

   public boolean canEmployeeWorkAssignment(Employee employee, Assignment assignment) {

      if (assignment == null) {
         return true;
      }

      EmployeeAssignment employeeAssignment = employee.getAssignment(assignment.getID());

      if (employeeAssignment != null) {
         return employeeAssignment.isActive();
      }

      return false;
   }
}
