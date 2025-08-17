package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.watson.server.dao.PreScheduleJobclassDAO;
import com.unifocus.watson.server.hibernate.entity.PreScheduleJobclass;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.JobList;
import com.unifocus.watson.server.scheduler.engine.model.PreScheduleParameters;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PreScheduleJobLoader {

   @Autowired private PreScheduleJobclassDAO preScheduleJobclassDAO;

   public void loadPreScheduledJobs(ScheduleModel scheduleModel) {

      JobList jobList = scheduleModel.getJobList();

      for (PreScheduleJobclass preScheduleJobclass : preScheduleJobclassDAO.findAllForProperty(scheduleModel.getProperty())) {

         JobData jobData = jobList.getJobData(preScheduleJobclass.getJob());

         if (jobData != null) {
            jobData.setPreScheduleParameters(new PreScheduleParameters(preScheduleJobclass.getOrderNo(),
                                                                       preScheduleJobclass.getGroupNo()));
         }
      }
   }
}
