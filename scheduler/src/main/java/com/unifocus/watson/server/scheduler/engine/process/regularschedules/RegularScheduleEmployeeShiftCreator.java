package com.unifocus.watson.server.scheduler.engine.process.regularschedules;

import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.ShiftCategory;
import com.unifocus.watson.server.scheduler.engine.misc.EmployeeShiftCreator;
import com.unifocus.watson.server.scheduler.engine.misc.PlannedShiftHelper;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedule;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import static com.unifocus.watson.common.labor.EmployeeShiftFlagConstants.*;

@Component
@Scope("prototype")
public class RegularScheduleEmployeeShiftCreator {

   @Autowired
   private EmployeeShiftCreator employeeShiftCreator;

   @Autowired
   private PlannedShiftHelper plannedShiftHelper;

   public EmployeeShift createEmployeeShift(ScheduleModel scheduleModel, RegularSchedule regularSchedule, LocalDate shiftDate) {

      ShiftCategory shiftCategory = null;
      Employee employee = regularSchedule.getEmployee();

      PlannedShift plannedShift = plannedShiftHelper.findOrCreateMatchingPlannedShift(regularSchedule, shiftDate, scheduleModel);

      return employeeShiftCreator.createShift(employee, plannedShift, shiftCategory, REGULAR_FLAG);
   }
}
