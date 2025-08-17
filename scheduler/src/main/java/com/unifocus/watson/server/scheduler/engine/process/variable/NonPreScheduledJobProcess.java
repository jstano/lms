package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class NonPreScheduledJobProcess {

   @Autowired private VariableJobSchedulingProcess variableJobSchedulingProcess;

   public void generateSchedulesForJobs(ScheduleModel scheduleModel) {

      variableJobSchedulingProcess.generateSchedulesForJobs(scheduleModel, scheduleModel.getJobList().getNonPreScheduledJobs());
   }
}
