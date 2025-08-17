package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeJobStatus;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.joda.time.LocalDate;

public class JobSeniorityDateComparator implements SeniorityComparator {

   @Override
   public int compare(Assignment job,
                      Assignment assignment,
                      LocalDate shiftDate,
                      EmployeeData employeeData1,
                      EmployeeData employeeData2) {

      LocalDate jobSeniorityDate1;
      LocalDate jobSeniorityDate2;

      if (job.isDepartmentalSeniority()) {
         jobSeniorityDate1 = getDepartmentSeniorityDate(employeeData1.getEmployee(), job, shiftDate);
         jobSeniorityDate2 = getDepartmentSeniorityDate(employeeData2.getEmployee(), job, shiftDate);
      }
      else {
         jobSeniorityDate1 = employeeData1.getEmployee().getEmployeeJobStatus(job, shiftDate).getSeniorityDate();
         jobSeniorityDate2 = employeeData2.getEmployee().getEmployeeJobStatus(job, shiftDate).getSeniorityDate();
      }

      return jobSeniorityDate1.compareTo(jobSeniorityDate2);
   }

   private LocalDate getDepartmentSeniorityDate(Employee employee, Assignment job, LocalDate shiftDate) {

      Assignment department = job.getParentAssignment();

      LocalDate bestSeniorityDate = null;

      for (EmployeeJobStatus employeeJobStatus : employee.getActiveEmployeeJobStatusesForDate(shiftDate)) {

         if (employeeJobStatus.getJob().getParentAssignment().getID() == department.getID()) {

            if (bestSeniorityDate == null || employeeJobStatus.getSeniorityDate().isBefore(bestSeniorityDate)) {
               bestSeniorityDate = employeeJobStatus.getSeniorityDate();
            }
         }
      }

      return bestSeniorityDate;
   }
}
