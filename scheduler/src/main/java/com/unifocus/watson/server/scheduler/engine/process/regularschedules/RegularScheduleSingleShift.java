package com.unifocus.watson.server.scheduler.engine.process.regularschedules;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.misc.CalculateDataSet;
import com.unifocus.watson.server.scheduler.engine.misc.ScheduleSaver;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedule;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class RegularScheduleSingleShift {

   @Autowired
   private ScheduleSaver scheduleSaver;
   @Autowired
   private RegularScheduleCanWorkChecker regularScheduleCanWorkChecker;
   @Autowired
   private RegularScheduleEmployeeShiftCreator regularScheduleEmployeeShiftCreator;
   @Autowired
   private CalculateDataSet calculateDataSet;

   public void scheduleRegularShift(ScheduleModel scheduleModel,
                                    RegularSchedule regularSchedule,
                                    LocalDate shiftDate) {

      EmployeeShift employeeShift = regularScheduleEmployeeShiftCreator.createEmployeeShift(scheduleModel, regularSchedule, shiftDate);

      EmployeeData employeeData = scheduleModel.getEmployeeList().getEmployeeData(regularSchedule.getEmployee());
      calculateDataSet.storeOvertimeAddShiftAndCalculate(scheduleModel, employeeData, employeeShift);

      if (regularScheduleCanWorkChecker.canEmployeeWorkShift(scheduleModel, employeeShift)) {
         scheduleSaver.saveSchedule(scheduleModel, employeeShift);
      }
      else {
         calculateDataSet.removeShiftAndCalculate(employeeData, employeeShift);
      }
   }
}
