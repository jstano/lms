package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.DayOfWeek;
import com.unifocus.watson.server.hibernate.entity.DayOffPattern;
import com.unifocus.watson.server.hibernate.entity.DayOffPlan;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeDayOffRotationPlanChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      DayOffPattern dayOffPattern = getDayOffPattern(employeeData);

      if (dayOffPattern == null) {
         return true;
      }

      boolean canWork = dayOffPattern.canWorkOnDayOfWeek(DayOfWeek.fromLocalDate(employeeShift.getShiftDate()));

      if (!canWork) {
         setNotesForEmployee(scheduleModel, employeeData, "Planned shift conflicts with the day off rotation plan rules");
      }

      return canWork;
   }

   private DayOffPattern getDayOffPattern(EmployeeData employeeData) {

      DayOffPlan dayOffPlan = employeeData.getEmployee().getDayOffPlan();

      if (dayOffPlan == null) {
         return null;
      }

      return dayOffPlan.getDayOffPattern(employeeData.getEmployee().getCurrentPatternNo());
   }
}
