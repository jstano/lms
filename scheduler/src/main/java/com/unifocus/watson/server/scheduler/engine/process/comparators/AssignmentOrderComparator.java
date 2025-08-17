package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeAssignment;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.joda.time.LocalDate;

public class AssignmentOrderComparator implements SeniorityComparator {

   @Override
   public int compare(Assignment job,
                      Assignment assignment,
                      LocalDate shiftDate,
                      EmployeeData employeeData1,
                      EmployeeData employeeData2) {

      if (assignment == null) {
         return 0;
      }

      EmployeeAssignment employee1Assignment = employeeData1.getEmployee().getAssignment(assignment.getID());
      EmployeeAssignment employee2Assignment = employeeData2.getEmployee().getAssignment(assignment.getID());

      int employee1OrderNo = Integer.MAX_VALUE;
      int employee2OrderNo = Integer.MAX_VALUE;

      if (employee1Assignment != null && employee1Assignment.isActive()) {
         employee1OrderNo = employee1Assignment.getOrderNo();
      }

      if (employee2Assignment != null && employee2Assignment.isActive()) {
         employee2OrderNo = employee2Assignment.getOrderNo();
      }

      if (employee1OrderNo < employee2OrderNo) {
         return -1;
      }

      if (employee1OrderNo > employee2OrderNo) {
         return 1;
      }

      return 0;
   }
}
