package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class DefaultPlannedShiftSorter extends AbstractByDayPlannedShiftSorter {

   @Override
   protected List<LocalDate> sortDates(ScheduleModel scheduleModel, JobData jobData) {

      return scheduleModel.getDateRange().getDates();
   }
}
