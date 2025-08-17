package com.unifocus.watson.server.scheduler.engine.process;

import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.variable.NonPreScheduledJobProcess;
import com.unifocus.watson.server.scheduler.engine.process.variable.PreScheduledJobProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class VariableScheduleProcess {

   @Autowired private PreScheduledJobProcess preScheduledJobProcess;
   @Autowired private NonPreScheduledJobProcess nonPreScheduledJobProcess;

   public void scheduleVariableEmployees(ScheduleModel scheduleModel) {

      preScheduledJobProcess.generateSchedulesForJobs(scheduleModel);

      nonPreScheduledJobProcess.generateSchedulesForJobs(scheduleModel);
   }
}
