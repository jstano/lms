package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.Schedules;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class WeeklyAssignmentRotationPlanChecker implements RotationPlanChecker, WeeklyRotationPlanCheckerContext {

   @Autowired private WeeklyRotationPlanCheckerFactory weeklyRotationPlanCheckerFactory;

   @Override
   public boolean canEmployeeWorkShift(EmployeeData employeeData, EmployeeShift employeeShift, RotationPlan rotationPlan) {

      return weeklyRotationPlanCheckerFactory.getInstance(this).canEmployeeWorkShift(employeeData, employeeShift, rotationPlan);
   }

   @Override
   public boolean hasMatchingShiftOnDate(Schedules schedules, EmployeeShift employeeShift, LocalDate date) {

      return schedules.hasShiftWithAssignmentOnDate(employeeShift.getAssignment(), date);
   }
}
