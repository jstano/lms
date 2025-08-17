package com.unifocus.watson.server.scheduler.engine.process.regularschedules;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedules;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class RegularScheduleGenerator {

   @Autowired
   private RegularScheduleSingleDate regularScheduleSingleDate;

   public void scheduleEmployees(ScheduleModel scheduleModel,
                                 RegularSchedules regularSchedules) {

      for (JobData jobData : scheduleModel.getJobList().getAllJobs()) {

         for (LocalDate shiftDate : scheduleModel.getDateRange()) {

            regularScheduleSingleDate.scheduleDate(scheduleModel,
                                                   regularSchedules,
                                                   jobData,
                                                   shiftDate);
         }
      }
   }
}
