package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.DTUtil;
import com.unifocus.tbx.core.datetimerange.DateTimeRange;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDateTime;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeMinHoursOffChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift scheduleShift) {

      double minHoursOff = employeeData.getMinHoursOff(scheduleShift.getAssignment() == null ? scheduleShift.getJob() : scheduleShift.getAssignment());

      DateTimeRange scheduleShiftDateTimeRange = scheduleShift.toDateTimeRange();
      LocalDateTime scheduleShiftStartDateTime = scheduleShiftDateTimeRange.getStartDateTime();
      LocalDateTime scheduleShiftEndDateTime = scheduleShiftDateTimeRange.getEndDateTime();

      for (EmployeeShift employeeShift : employeeData.getDataSet().getShifts()) {

         DateTimeRange employeeShiftDateTimeRange = employeeShift.toDateTimeRange();
         LocalDateTime employeeShiftStartDateTime = employeeShiftDateTimeRange.getStartDateTime();
         LocalDateTime employeeShiftEndDateTime = employeeShiftDateTimeRange.getEndDateTime();

         double hoursBetween = Double.MAX_VALUE;

         // employee shift ends before the schedule shift starts
         if (employeeShiftEndDateTime.isOnOrBefore(scheduleShiftStartDateTime)) {
            hoursBetween = DTUtil.durationInFractionalHours(employeeShiftEndDateTime, scheduleShiftStartDateTime);
         }

         // employee shift starts after the schedule shift ends
         else if (employeeShiftStartDateTime.isOnOrAfter(scheduleShiftEndDateTime)) {
            hoursBetween = DTUtil.durationInFractionalHours(scheduleShiftEndDateTime, employeeShiftStartDateTime);
         }

         if (hoursBetween < minHoursOff) {
            setNotesForEmployee(scheduleModel, employeeData, "Planned shift conflicts with minimum hours off rules");

            return false;
         }
      }

      return true;
   }
}
