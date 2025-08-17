package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedule;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PlannedShiftHelper {

   @Autowired
   private PlannedShiftMatcher plannedShiftMatcher;

   @Autowired
   private PlannedShiftCreator plannedShiftCreator;

   public PlannedShift findOrCreateMatchingPlannedShift(RegularSchedule regularSchedule, LocalDate shiftDate, ScheduleModel scheduleModel) {

      JobData jobData = scheduleModel.getJobList().getJobData(regularSchedule.getJob(shiftDate));

      PlannedShift plannedShift = plannedShiftMatcher.findMatchingPlannedShift(regularSchedule, shiftDate, jobData);

      if (plannedShift != null) {
         return plannedShift;
      }

      return plannedShiftCreator.createPlannedShift(regularSchedule, shiftDate);
   }
}
