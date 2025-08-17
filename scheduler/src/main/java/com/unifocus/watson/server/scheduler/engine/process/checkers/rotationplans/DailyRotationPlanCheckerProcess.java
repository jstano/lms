package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import com.unifocus.tbx.core.daterange.ArbitraryDateRange;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.Schedules;
import org.joda.time.LocalDate;

import java.util.ArrayList;

public class DailyRotationPlanCheckerProcess implements RotationPlanChecker {

   private final DailyRotationPlanCheckerContext dailyRotationPlanCheckerContext;

   public DailyRotationPlanCheckerProcess(DailyRotationPlanCheckerContext dailyRotationPlanCheckerContext) {

      this.dailyRotationPlanCheckerContext = dailyRotationPlanCheckerContext;
   }

   @Override
   public boolean canEmployeeWorkShift(EmployeeData employeeData, EmployeeShift employeeShift, RotationPlan rotationPlan) {

      if (!RotationPlanUtils.isRotationPlanApplicable(employeeData, rotationPlan)) {
         return true;
      }

      LocalDate shiftDate = employeeShift.getShiftDate();

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();
      ArrayList<EmployeeShift> employeeShifts = new ArrayList<EmployeeShift>(dataSet.getShifts());
      employeeShifts.remove(employeeShift);
      Schedules schedules = new Schedules(employeeShifts, dataSet.getTimeOffRequests());

      int rotationInterval = dailyRotationPlanCheckerContext.getRotationInterval(employeeData, rotationPlan, shiftDate);

      for (LocalDate date : ArbitraryDateRange.of(shiftDate.minusDays(rotationInterval), shiftDate.plusDays(rotationInterval))) {

         if (!date.equals(shiftDate)) {
            if (hasMatchingShiftOnDate(employeeShift, schedules, date)) {
               return false;
            }
         }
      }

      return true;
   }

   private boolean hasMatchingShiftOnDate(EmployeeShift employeeShift, Schedules schedules, LocalDate date) {

      return dailyRotationPlanCheckerContext.hasMatchingShiftOnDate(schedules, employeeShift, date);
   }
}
