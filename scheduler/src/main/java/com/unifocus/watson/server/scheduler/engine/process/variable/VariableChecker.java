package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.AssignmentSortOrder;
import com.unifocus.watson.server.hibernate.entity.EmployeeJobStatus;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.process.comparators.SeniorityComparator;
import com.unifocus.watson.server.scheduler.engine.process.comparators.SeniorityComparatorFactory;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class VariableChecker {

   public boolean isEmployeeBetter(PlannedShift plannedShift,
                                   EmployeeData employeeToCheck,
                                   EmployeeData currentBestEmployee) {

      int result = compareJobScheduleOrders(plannedShift, employeeToCheck, currentBestEmployee);

      if (result < 0) {
         return true;
      }
      else if (result > 0) {
         return false;
      }

      result = compareEmployees(plannedShift, employeeToCheck, currentBestEmployee);

      if (result < 0) {
         return true;
      }

      return false;
   }

   private int compareJobScheduleOrders(PlannedShift plannedShift, EmployeeData employeeData1, EmployeeData employeeData2) {

      EmployeeJobStatus employeeJobStatus1 = employeeData1.getEmployee().getEmployeeJobStatus(plannedShift.getJob(), plannedShift.getShiftDate());
      EmployeeJobStatus employeeJobStatus2 = employeeData2.getEmployee().getEmployeeJobStatus(plannedShift.getJob(), plannedShift.getShiftDate());

      if (employeeJobStatus1.isHome() && !employeeJobStatus2.isHome()) {
         return -1;
      }

      if (!employeeJobStatus1.isHome() && employeeJobStatus2.isHome()) {
         return 1;
      }

      return employeeJobStatus1.getScheduleOrder() - employeeJobStatus2.getScheduleOrder();
   }

   private int compareEmployees(PlannedShift plannedShift, EmployeeData employeeData1, EmployeeData employeeData2) {

      Assignment job = plannedShift.getJob();
      Assignment assignment = plannedShift.getAssignment();
      LocalDate shiftDate = plannedShift.getShiftDate();

      for (AssignmentSortOrder assignmentSortOrder : job.getSortOrder()) {

         SeniorityComparator seniorityComparator = SeniorityComparatorFactory.getComparator(assignmentSortOrder.getType());

         int result = seniorityComparator.compare(job, assignment, shiftDate, employeeData1, employeeData2);

         if (result != 0) {
            return result;
         }
      }

      return 0;
   }
}
