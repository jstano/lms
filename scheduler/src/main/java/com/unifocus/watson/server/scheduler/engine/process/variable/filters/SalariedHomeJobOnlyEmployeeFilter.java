package com.unifocus.watson.server.scheduler.engine.process.variable.filters;

import com.unifocus.watson.common.enums.EmployeePayType;
import com.unifocus.watson.server.hibernate.entity.EmployeeJobStatus;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class SalariedHomeJobOnlyEmployeeFilter implements EmployeeFilter {

   @Override
   public String getName() {

      return "Salaried, Home Job Only";
   }

   @Override
   public boolean includeEmployee(ScheduleModel scheduleModel, EmployeeData employeeData, PlannedShift plannedShift) {

      EmployeeJobStatus employeeJobStatus = employeeData.getEmployee().getEmployeeJobStatus(plannedShift.getJob(),
                                                                                            plannedShift.getShiftDate());

      if (employeeJobStatus == null) {
         return false;
      }

      if (employeeJobStatus.isSubOnly()) {
         return false;
      }

      if (!employeeJobStatus.isHome()) {
         return false;
      }

      return employeeJobStatus.getPayType() == EmployeePayType.SALARIED_NON_EXEMPT || employeeJobStatus.getPayType() == EmployeePayType.SALARIED_EXEMPT;
   }
}
