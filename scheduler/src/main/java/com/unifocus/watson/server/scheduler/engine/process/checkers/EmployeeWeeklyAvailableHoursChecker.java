package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.common.enums.ScheduleMode;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeWeeklyAvailableHoursChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      if (scheduleModel.getProperty().getScheduleMode() != ScheduleMode.WEEKLY) {
         return true;
      }

      DateRange plannedShiftWeek = scheduleModel.getWeekForDate(employeeShift.getShiftDate());

      double hoursAvailable = getHoursAvailable(employeeData, scheduleModel.getJobList().getJobData(employeeShift.getJob()), plannedShiftWeek);
      double hoursScheduled = getScheduledHoursForWeek(employeeData, plannedShiftWeek);

      return hoursScheduled <= hoursAvailable;
   }

   private double getHoursAvailable(EmployeeData employeeData, JobData jobData, DateRange plannedShiftWeek) {

      return employeeData.getWeeklyAvailableHours(jobData).getHoursAvailableForWeek(plannedShiftWeek.getEndDate());
   }

   private double getScheduledHoursForWeek(EmployeeData employeeData, DateRange plannedShiftWeek) {

      double scheduledHoursForWeek = 0.0;

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();

      for (EmployeeShift employeeShift : dataSet.getShiftsForDateRange(plannedShiftWeek)) {

         scheduledHoursForWeek += employeeShift.getNetHours();
      }

      return scheduledHoursForWeek;
   }
}
