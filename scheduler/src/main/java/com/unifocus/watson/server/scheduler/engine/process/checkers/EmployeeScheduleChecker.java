package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.datetimerange.DateTimeRange;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeScheduleChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift scheduleShift) {

      DateTimeRange dateTimeRangeToCheck = scheduleShift.toDateTimeRange();

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();

      for (EmployeeShift employeeShift : dataSet.getShifts()) {

         if (scheduleShift != employeeShift && dateTimeRangeToCheck.overlapsExclusive(employeeShift.toDateTimeRange())) {
            setNotesForEmployee(scheduleModel, employeeData, "Planned shift overlaps with existing schedules");

            return false;
         }
      }

      return true;
   }
}
