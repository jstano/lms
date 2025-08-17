package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeJobStatus;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.joda.time.LocalDate;

public class JobRankComparator implements SeniorityComparator {

   @Override
   public int compare(Assignment job,
                      Assignment assignment,
                      LocalDate shiftDate,
                      EmployeeData employeeData1,
                      EmployeeData employeeData2) {

      int jobRank1;
      int jobRank2;

      if (job.isDepartmentalSeniority()) {
         jobRank1 = getDepartmentSeniorityRank(employeeData1.getEmployee(), job, shiftDate);
         jobRank2 = getDepartmentSeniorityRank(employeeData2.getEmployee(), job, shiftDate);
      }
      else {
         jobRank1 = employeeData1.getEmployee().getEmployeeJobStatus(job, shiftDate).getRank();
         jobRank2 = employeeData2.getEmployee().getEmployeeJobStatus(job, shiftDate).getRank();
      }

      if (jobRank1 == jobRank2) {
         return 0;
      }

      if (jobRank1 < jobRank2) {
         return -1;
      }

      return 1;
   }

   private int getDepartmentSeniorityRank(Employee employee, Assignment job, LocalDate shiftDate) {

      Assignment department = job.getParentAssignment();

      int bestRank = 0;

      for (EmployeeJobStatus employeeJobStatus : employee.getActiveEmployeeJobStatusesForDate(shiftDate)) {

         if (employeeJobStatus.getJob().getParentAssignment().getID() == department.getID()) {

            if (bestRank == 0 || employeeJobStatus.getRank() < bestRank) {
               bestRank = employeeJobStatus.getRank();
            }
         }
      }

      return bestRank;
   }
}
