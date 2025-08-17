package com.unifocus.watson.server.scheduler.engine.process.projectedhoursreducers;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class DefaultProjectedHoursReducer implements ProjectedHoursReducer {

   @Override
   public void reduceProjectedHours(ScheduleModel scheduleModel, JobData jobData) {

   }
}
