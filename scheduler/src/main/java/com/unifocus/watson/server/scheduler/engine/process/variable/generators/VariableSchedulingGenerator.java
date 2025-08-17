package com.unifocus.watson.server.scheduler.engine.process.variable.generators;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;

public interface VariableSchedulingGenerator {

   void generateSchedules(ScheduleModel scheduleModel, JobData jobData);
}
