package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeJobStatusChecker {

   public boolean canEmployeeWorkJobOnDate(Employee employee, Assignment job, LocalDate date) {

      if (!employee.isActiveOnDate(date)) {
         return false;
      }

      if (job != null && !employee.isActiveJobOnDate(job, date)) {
         return false;
      }

      return true;
   }
}
