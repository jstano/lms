package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class ScheduleSaver {

   public void saveSchedule(ScheduleModel scheduleModel, EmployeeShift employeeShift) {
      Assignment job = employeeShift.getJob();
      JobData jobData = scheduleModel.getJobList().getJobData(job);
      LocalDate shiftDate = employeeShift.getShiftDate();
      PlannedShift plannedShift = employeeShift.getPlannedShift();

      jobData.getScheduledHours().addHoursToDate(shiftDate, employeeShift.getNetHours());

      scheduleModel.getNewShiftList().addEmployeeShift(employeeShift);

      if (plannedShift.getID() == 0) {
         scheduleModel.getNewShiftList().addPlannedShift(plannedShift);
      }
      else {
         jobData.removePlannedShift(plannedShift);
      }
   }
}
