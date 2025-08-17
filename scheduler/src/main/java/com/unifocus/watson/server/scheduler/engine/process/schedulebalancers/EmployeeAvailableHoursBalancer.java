package com.unifocus.watson.server.scheduler.engine.process.schedulebalancers;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.misc.EmployeeDataServices;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeList;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeAvailableHoursBalancer {

   @Autowired private EmployeeDataServices employeeDataServices;

   public void computeBalanceFactor(ScheduleModel scheduleModel, JobData jobData) {

      EmployeeList employeeList = scheduleModel.getEmployeeList();
      Assignment job = jobData.getJob();

      double projectedHours = sumProjectedHours(scheduleModel, jobData);
      double availableHours = sumEmployeeAvailableHours(scheduleModel, employeeList, job);

      if (availableHours > projectedHours) {
         jobData.setBalanceFactor(1.0 - ((availableHours - projectedHours) / availableHours));
      }
   }

   private double sumEmployeeAvailableHours(ScheduleModel scheduleModel, EmployeeList employeeList, Assignment job) {

      return employeeDataServices.sumEmployeeAvailableHours(employeeList.getEmployeesWithJob(job, scheduleModel.getDateRange().getStartDate()));
   }

   private double sumProjectedHours(ScheduleModel scheduleModel, JobData jobData) {

      return jobData.getProjectedHours().sumHoursForDateRange(scheduleModel.getDateRange());
   }
}
