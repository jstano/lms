package com.unifocus.watson.server.scheduler.engine.process.regularschedules;

import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedule;
import com.unifocus.watson.server.scheduler.engine.process.comparators.EmployeeSeniorityComparator;
import org.joda.time.LocalDate;

import java.util.Comparator;

public class EmployeeRegularPeriodComparator implements Comparator<RegularSchedule> {

   private final EmployeeSeniorityComparator employeeSeniorityComparator;

   public EmployeeRegularPeriodComparator(JobData jobData, LocalDate shiftDate) {

      employeeSeniorityComparator = new EmployeeSeniorityComparator(jobData, shiftDate);
   }

   @Override
   public int compare(RegularSchedule regularSchedule1, RegularSchedule regularSchedule2) {

      EmployeeData employeeData1 = regularSchedule1.getEmployeeData();
      EmployeeData employeeData2 = regularSchedule2.getEmployeeData();

      return employeeSeniorityComparator.compare(employeeData1,
                                                 employeeData2);
   }
}
