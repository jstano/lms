package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.joda.time.LocalDate;

public class FullTimeComparator implements SeniorityComparator {

   @Override
   public int compare(Assignment job,
                      Assignment assignment,
                      LocalDate shiftDate,
                      EmployeeData employeeData1,
                      EmployeeData employeeData2) {

      boolean fullTime1 = employeeData1.getEmployee().getWorkClass().isFulltime();
      boolean fullTime2 = employeeData2.getEmployee().getWorkClass().isFulltime();

      if (fullTime1 && !fullTime2) {
         return -1;
      }

      if (!fullTime1 && fullTime2) {
         return 1;
      }

      return 0;
   }
}
