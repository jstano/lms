package com.unifocus.watson.server.scheduler.engine.process;

import com.unifocus.tbx.core.ResourceMgr;
import com.unifocus.watson.common.labor.EmployeeShiftFlagConstants;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.PreSchedule;
import com.unifocus.watson.server.scheduler.engine.io.PreScheduleLoader;
import com.unifocus.watson.server.scheduler.engine.misc.CalculateDataSet;
import com.unifocus.watson.server.scheduler.engine.misc.EmployeeShiftCreator;
import com.unifocus.watson.server.scheduler.engine.misc.PlannedShiftCreator;
import com.unifocus.watson.server.scheduler.engine.misc.ScheduleSaver;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeTimeOffChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PreScheduleProcess {

   @Autowired
   private PreScheduleLoader preScheduleLoader;
   @Autowired
   private ScheduleSaver scheduleSaver;
   @Autowired
   private PlannedShiftCreator plannedShiftCreator;
   @Autowired
   private EmployeeShiftCreator employeeShiftCreator;
   @Autowired
   private EmployeeTimeOffChecker employeeTimeOffChecker;
   @Autowired
   private CalculateDataSet calculateDataSet;

   public void preScheduleEmployees(ScheduleModel scheduleModel) {

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_schedulingPreScheduledEmployees"));

      for (PreSchedule preSchedule : preScheduleLoader.loadPreSchedules(scheduleModel)) {

         EmployeeData employeeData = scheduleModel.getEmployeeList().getEmployeeData(preSchedule.getEmployee());

         PlannedShift plannedShift = plannedShiftCreator.createPlannedShift(preSchedule);
         EmployeeShift employeeShift = createEmployeeShift(preSchedule, plannedShift);

         calculateDataSet.storeOvertimeAddShiftAndCalculate(scheduleModel, employeeData, employeeShift);

         if (employeeTimeOffChecker.canEmployeeWorkShift(scheduleModel, employeeData, employeeShift)) {

            scheduleSaver.saveSchedule(scheduleModel, employeeShift);
         }
         else {

            calculateDataSet.removeShiftAndCalculate(employeeData, employeeShift);
         }
      }
   }

   private EmployeeShift createEmployeeShift(PreSchedule preSchedule, PlannedShift plannedShift) {

      return employeeShiftCreator.createShift(preSchedule.getEmployee(),
                                              plannedShift,
                                              preSchedule.getShiftCategory(),
                                              EmployeeShiftFlagConstants.PRESCHEDULE_FLAG);
   }
}
