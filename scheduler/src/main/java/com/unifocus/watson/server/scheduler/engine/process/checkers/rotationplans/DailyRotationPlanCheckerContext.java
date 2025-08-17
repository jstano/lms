package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.Schedules;
import org.joda.time.LocalDate;

public interface DailyRotationPlanCheckerContext {

   boolean hasMatchingShiftOnDate(Schedules schedules, EmployeeShift employeeShift, LocalDate date);

   int getRotationInterval(EmployeeData employeeData, RotationPlan rotationPlan, LocalDate date);
}
