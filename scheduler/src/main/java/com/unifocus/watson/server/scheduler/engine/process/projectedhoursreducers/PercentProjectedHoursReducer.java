package com.unifocus.watson.server.scheduler.engine.process.projectedhoursreducers;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.misc.EmployeeDataServices;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeList;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class PercentProjectedHoursReducer implements ProjectedHoursReducer {

   @Autowired private EmployeeDataServices employeeDataServices;

   @Override
   public void reduceProjectedHours(ScheduleModel scheduleModel, JobData jobData) {

      EmployeeList employeeList = scheduleModel.getEmployeeList();
      Assignment job = jobData.getJob();

      double projectedHours = sumProjectedHours(scheduleModel, jobData);
      double availableHours = sumEmployeeAvailableHours(employeeList.getEmployeesWithJob(job, scheduleModel.getDateRange().getStartDate()));

      // if projectedHours for week are more than hours available
      // then adjust each days projected hours by the percent short
      if (projectedHours > availableHours) {

         double percentShort = 1.0 - ((projectedHours - availableHours) / projectedHours);

         for (LocalDate date : scheduleModel.getDateRange()) {

            double projectedHoursForDate = jobData.getProjectedHours().getHoursForDate(date);

            jobData.getProjectedHours().setHoursForDate(date, projectedHoursForDate * percentShort);
         }
      }
   }

   private double sumProjectedHours(ScheduleModel scheduleModel, JobData jobData) {

      return jobData.getProjectedHours().sumHoursForDateRange(scheduleModel.getDateRange());
   }

   private double sumEmployeeAvailableHours(List<EmployeeData> employeeDataList) {

      return employeeDataServices.sumEmployeeAvailableHours(employeeDataList);
   }
}
