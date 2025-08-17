package com.unifocus.watson.server.scheduler.engine.process.projectedhoursreducers;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;

public interface ProjectedHoursReducer {

   void reduceProjectedHours(ScheduleModel scheduleModel, JobData jobData);
}
