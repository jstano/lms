package com.unifocus.watson.server.scheduler.engine.process.variable.generators;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class VariableByJobScheduleOrderGenerator extends AbstractVariableSchedulingGenerator {

   public void generateSchedules(ScheduleModel scheduleModel, JobData jobData) {

      int numberJobLevels = getNumberJobLevels(scheduleModel);

      for (int jobLevel = 1; jobLevel <= numberJobLevels; jobLevel++) {

         variableJobScheduler.scheduleJob(scheduleModel, jobData, jobLevel);
      }

      performCleanupPasses(scheduleModel, jobData, -1);
   }
}
