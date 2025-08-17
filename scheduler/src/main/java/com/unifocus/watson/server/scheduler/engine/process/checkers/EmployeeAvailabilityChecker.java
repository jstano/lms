package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.datetimerange.DateTimeRange;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.autosched.AvailPeriod;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class EmployeeAvailabilityChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      DateTimeRange shiftDateTimeRange = employeeShift.toDateTimeRange();
      JobData jobData = scheduleModel.getJobList().getJobData(employeeShift.getJob());

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();

      List<AvailPeriod> availPeriods;

      if (jobData.getBalanceLevel() == 0) {
         availPeriods = dataSet.getAvailability().getAvailPeriodsIncludingPreferred();
      }
      else {
         availPeriods = dataSet.getAvailability().getAvailPeriodsRequiredOffOnly();
      }

      for (AvailPeriod availPeriod : availPeriods) {

         if (shiftDateTimeRange.overlapsExclusive(availPeriod.toDateTimeRange())) {
            setNotesForEmployee(scheduleModel, employeeData, "Planned shift overlaps with availability");

            return false;
         }
      }

      return true;
   }
}
