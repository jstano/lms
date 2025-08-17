package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.datetimerange.DateTimeRange;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.EmployeeTimeOff;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeTimeOffChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      DateTimeRange dateTimeRangeToCheck = employeeShift.toDateTimeRange();

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();

      for (EmployeeTimeOff timeOffRequest : dataSet.getTimeOffRequests()) {

         if (dateTimeRangeToCheck.overlaps(timeOffRequest.toDateTimeRange())) {
            setNotesForEmployee(scheduleModel, employeeData, "Planned shift overlaps with approved time off request");

            return false;
         }
      }

      return true;
   }
}
