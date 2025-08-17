package com.unifocus.watson.server.scheduler.engine.process.variable.generators;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class VariableBySeniorityGenerator extends AbstractVariableSchedulingGenerator {

   public void generateSchedules(ScheduleModel scheduleModel, JobData jobData) {

      variableJobScheduler.scheduleJob(scheduleModel, jobData, -1);

      performCleanupPasses(scheduleModel, jobData, -1);
   }
}
