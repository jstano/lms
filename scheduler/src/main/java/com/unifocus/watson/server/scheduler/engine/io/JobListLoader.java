package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.watson.common.labor.planner.GenerateSchedulesParameters;
import com.unifocus.watson.server.common.engine.JobLoader;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.JobList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class JobListLoader {

   @Autowired private JobLoader jobLoader;

   public JobList loadJobList(GenerateSchedulesParameters generateSchedulesParameters) {

      List<Assignment> jobs = jobLoader.loadJobs(generateSchedulesParameters);

      JobList jobList = new JobList();

      for (Assignment job : jobs) {

         jobList.addJobData(new JobData(job));
      }

      return jobList;
   }
}
