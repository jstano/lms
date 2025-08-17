package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import com.unifocus.tbx.core.daterange.ArbitraryDateRange;
import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.Schedules;
import org.joda.time.LocalDate;

import java.util.ArrayList;

public class WeeklyRotationPlanCheckerProcess implements RotationPlanChecker {

   private final WeeklyRotationPlanCheckerContext weeklyRotationPlanCheckerContext;

   public WeeklyRotationPlanCheckerProcess(WeeklyRotationPlanCheckerContext weeklyRotationPlanCheckerContext) {

      this.weeklyRotationPlanCheckerContext = weeklyRotationPlanCheckerContext;
   }

   @Override
   public boolean canEmployeeWorkShift(EmployeeData employeeData, EmployeeShift employeeShift, RotationPlan rotationPlan) {

      if (!RotationPlanUtils.isRotationPlanApplicable(employeeData, rotationPlan)) {
         return true;
      }

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();
      ArrayList<EmployeeShift> employeeShifts = new ArrayList<EmployeeShift>(dataSet.getShifts());
      employeeShifts.remove(employeeShift);
      Schedules schedules = new Schedules(employeeShifts, dataSet.getTimeOffRequests());

      LocalDate plannedShiftDate = employeeShift.getShiftDate();
      int consecutiveDaysAllowed = rotationPlan.getRotateInterval();

      DateRange priorDateRange = ArbitraryDateRange.of(plannedShiftDate.minusDays(1), plannedShiftDate.minusDays(consecutiveDaysAllowed));
      DateRange futureDateRange = ArbitraryDateRange.of(plannedShiftDate.plusDays(1), plannedShiftDate.plusDays(consecutiveDaysAllowed));

      int consecutiveShiftsBefore = countConsecutiveDays(employeeShift, schedules, priorDateRange);
      int consecutiveShiftsAfter = countConsecutiveDays(employeeShift, schedules, futureDateRange);

      return consecutiveShiftsBefore + consecutiveShiftsAfter + 1 <= consecutiveDaysAllowed;
   }

   private int countConsecutiveDays(EmployeeShift employeeShift, Schedules schedules, DateRange dateRange) {

      int numberOfMatchedShifts = 0;

      for (LocalDate date : dateRange) {
         if (!hasMatchingShiftOnDate(employeeShift, schedules, date)) {
            break;
         }

         numberOfMatchedShifts++;
      }

      return numberOfMatchedShifts;
   }

   private boolean hasMatchingShiftOnDate(EmployeeShift employeeShift, Schedules schedules, LocalDate date) {

      return weeklyRotationPlanCheckerContext.hasMatchingShiftOnDate(schedules, employeeShift, date);
   }
}
