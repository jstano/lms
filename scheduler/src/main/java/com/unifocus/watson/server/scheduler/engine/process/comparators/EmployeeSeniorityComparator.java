package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.AssignmentSortOrder;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import org.joda.time.LocalDate;

import java.util.Comparator;

public class EmployeeSeniorityComparator implements Comparator<EmployeeData> {

   private final JobData jobData;
   private final LocalDate shiftDate;

   public EmployeeSeniorityComparator(JobData jobData, LocalDate shiftDate) {

      this.jobData = jobData;
      this.shiftDate = shiftDate;
   }

   @Override
   public int compare(EmployeeData employeeData1, EmployeeData employeeData2) {

      for (AssignmentSortOrder assignmentSortOrder : jobData.getJob().getSortOrder()) {

         SeniorityComparator seniorityComparator = SeniorityComparatorFactory.getComparator(assignmentSortOrder.getType());

         int result = seniorityComparator.compare(jobData.getJob(), null, shiftDate, employeeData1, employeeData2);

         if (result != 0) {
            return result;
         }
      }

      return 0;
   }
}
