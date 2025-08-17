package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.calcshift.SchedulesTimeCardCalculator;
import com.unifocus.watson.server.labor.calcshift.rules.ScheduleLunchRunner;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class CalculateDataSet {

   @Autowired private SchedulesTimeCardCalculator schedulesTimeCardCalculator;
   @Autowired private ScheduleLunchRunner scheduleLunchRunner;

   public void distributeHoursForDataSet(EmployeeData employeeData) {

      schedulesTimeCardCalculator.calculateOvertimeForScheduleCalcDataSet(employeeData.getDataSet());
   }

   public void distributeHoursForShift(EmployeeShift employeeShift) {

      // the shift will distribute the reg hours when auto ot and dt are set
      employeeShift.setAutoOTHours(0);
      employeeShift.setAutoDTHours(0);
   }

   public void adjustShiftForLunch(EmployeeData employeeData, EmployeeShift employeeShift) {

      scheduleLunchRunner.runRules(employeeData.getDataSet(), employeeShift);
   }

   public void storeOvertimeAddShiftAndCalculate(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      employeeData.storePreScheduleCheckOvertime(scheduleModel.getDateRange());

      employeeData.addEmployeeShift(employeeShift);

      adjustShiftForLunch(employeeData, employeeShift);

      distributeHoursForDataSet(employeeData);
   }

   public void removeShiftAndCalculate(EmployeeData employeeData, EmployeeShift employeeShift) {
      employeeData.removeEmployeeShift(employeeShift);
      distributeHoursForDataSet(employeeData);
   }
}
