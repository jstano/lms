package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.watson.server.dao.PreScheduleDAO;
import com.unifocus.watson.server.hibernate.entity.PreSchedule;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class PreScheduleLoader {

   @Autowired
   private PreScheduleDAO preScheduleDAO;

   public List<PreSchedule> loadPreSchedules(ScheduleModel scheduleModel) {

      return preScheduleDAO.loadPreSchedulesForJobsAndDateRange(scheduleModel.getJobList().getJobIDs(),
                                                                scheduleModel.getDateRange());
   }
}
