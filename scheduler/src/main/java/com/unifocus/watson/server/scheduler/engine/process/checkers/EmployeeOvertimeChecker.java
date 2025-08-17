package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeOvertimeChecker extends AbstractCanWorkChecker {

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();

      double newOT = dataSet.getOvertimeForDateRange(scheduleModel.getDateRange());
      double oldOT = employeeData.getPreScheduleCheckOvertime();

      boolean canWork = newOT <= oldOT;

      if (!canWork) {
         setNotesForEmployee(scheduleModel, employeeData, "The planned shift will cause the employee to be scheduled for overtime");
      }

      return canWork;
   }
}
