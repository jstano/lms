package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;

public interface RotationPlanChecker {

   boolean canEmployeeWorkShift(EmployeeData employeeData, EmployeeShift employeeShift, RotationPlan rotationPlan);
}
