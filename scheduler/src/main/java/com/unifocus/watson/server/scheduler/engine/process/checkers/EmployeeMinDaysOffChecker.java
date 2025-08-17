package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.Schedules;
import org.joda.time.DateTimeConstants;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
public class EmployeeMinDaysOffChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      int minDaysOff = getMinDaysOff(employeeData, employeeShift);

      if (minDaysOff <= 0) {
         return true;
      }

      boolean canWork = areConsecutiveDaysOffInBounds(employeeData, employeeShift, minDaysOff);

      if (!canWork) {
         setNotesForEmployee(scheduleModel, employeeData, "Planned shift conflicts with the minimum days off rules");
      }

      return canWork;
   }


   private int getMinDaysOff(EmployeeData employeeData, EmployeeShift employeeShift) {

      Assignment assignment = employeeShift.getAssignment() == null ? employeeShift.getJob() : employeeShift.getAssignment();

      int minDaysOff = employeeData.getMinDaysOff(assignment);

      if (minDaysOff > 3) {
         minDaysOff = 3;
      }

      return minDaysOff;
   }

   private boolean areConsecutiveDaysOffInBounds(EmployeeData employeeData, EmployeeShift employeeShift, int minDaysOff) {

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();
      List<EmployeeShift> shifts = new ArrayList<EmployeeShift>(dataSet.getShifts());
      shifts.remove(employeeShift);

      Schedules schedules = new Schedules(shifts, dataSet.getTimeOffRequests());
      LocalDate shiftDate = employeeShift.getShiftDate();

      int consecutiveDaysBeforeDate = schedules.determineConsecutiveDaysPriorDates(shiftDate, minDaysOff);
      int consecutiveDaysAfterDate = schedules.determineConsecutiveDaysFutureDates(shiftDate, minDaysOff);

      return consecutiveDaysBeforeDate + consecutiveDaysAfterDate + minDaysOff < DateTimeConstants.DAYS_PER_WEEK;
   }
}
