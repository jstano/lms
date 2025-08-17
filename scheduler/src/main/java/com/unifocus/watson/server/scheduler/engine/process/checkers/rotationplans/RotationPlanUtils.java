package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import com.unifocus.watson.common.enums.EmployeeType;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;

public final class RotationPlanUtils {

   static boolean isRotationPlanApplicable(EmployeeData employeeData, RotationPlan rotationPlan) {
      if ((employeeData.getEmployee().getEmployeeType() == EmployeeType.REGULAR && !rotationPlan.isApplyToRegularEmployees()) ||
          (employeeData.getEmployee().getEmployeeType() == EmployeeType.PERMANENT && !rotationPlan.isApplyToPermanentEmployees())) {
         return false;
      }
      return true;
   }
   private RotationPlanUtils() {};
}
