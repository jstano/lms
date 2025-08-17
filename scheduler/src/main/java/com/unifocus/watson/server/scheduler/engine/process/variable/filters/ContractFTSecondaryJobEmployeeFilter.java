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
public class ContractFTSecondaryJobEmployeeFilter implements EmployeeFilter {

   private static final double FULL_TIME_CONTRACT_HOURS_PER_WEEK = 39.0;

   @Override
   public String getName() {

      return "Contract FT, Secondary Job";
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

      if (employeeJobStatus.isHome()) {
         return false;
      }

      double weeklyContractHours = employeeJobStatus.getContractHours();

      return employeeJobStatus.getPayType() == EmployeePayType.CONTRACT && weeklyContractHours >= FULL_TIME_CONTRACT_HOURS_PER_WEEK;
   }
}
