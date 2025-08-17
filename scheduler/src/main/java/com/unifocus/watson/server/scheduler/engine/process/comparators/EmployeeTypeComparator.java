package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.common.enums.EmployeeType;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.joda.time.LocalDate;

import java.util.List;

public class EmployeeTypeComparator implements SeniorityComparator {

   @Override
   public int compare(Assignment job,
                      Assignment assignment,
                      LocalDate shiftDate,
                      EmployeeData employeeData1,
                      EmployeeData employeeData2) {

      EmployeeType employeeType1 = employeeData1.getEmployee().getEmployeeType();
      EmployeeType employeeType2 = employeeData2.getEmployee().getEmployeeType();

      if (employeeType1 == employeeType2) {
         return 0;
      }

      List<EmployeeType> employeeTypeSortOrder = EmployeeType.getEmployeeTypeSortOrder();

      int employeeType1Index = employeeTypeSortOrder.indexOf(employeeType1);
      int employeeType2Index = employeeTypeSortOrder.indexOf(employeeType2);

      return employeeType1Index - employeeType2Index;
   }
}
