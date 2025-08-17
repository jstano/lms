package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.joda.time.LocalDate;

public class DefaultSeniorityComparator implements SeniorityComparator {

   @Override
   public int compare(Assignment job,
                      Assignment assignment,
                      LocalDate shiftDate,
                      EmployeeData employeeData1,
                      EmployeeData employeeData2) {

      int emp1Random = employeeData1.getRandom();
      int emp2Random = employeeData2.getRandom();
      int emp1Weight = employeeData1.getWeight();
      int emp2Weight = employeeData2.getWeight();

      if (emp1Random < emp2Random) {
         return -1;
      }

      if (emp1Random > emp2Random) {
         return 1;
      }

      if (emp1Weight < emp2Weight) {
         return -1;
      }

      if (emp1Weight > emp2Weight) {
         return 1;
      }

      return employeeData1.getEmployee().getName().toLowerCase().compareTo(employeeData2.getEmployee().getName().toLowerCase());
   }
}
