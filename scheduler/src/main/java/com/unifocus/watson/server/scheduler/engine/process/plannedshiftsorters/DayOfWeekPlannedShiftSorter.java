package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.tbx.core.DayOfWeek;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
public class DayOfWeekPlannedShiftSorter extends AbstractByDayPlannedShiftSorter {

   @Override
   protected List<LocalDate> sortDates(ScheduleModel scheduleModel, JobData jobData) {

      List<LocalDate> sortedDates = new ArrayList<LocalDate>();

      for (DayOfWeek dayOfWeek : jobData.getJob().getDayOfWeekOrder()) {

         for (LocalDate date : scheduleModel.getDateRange()) {

            if (DayOfWeek.fromLocalDate(date) == dayOfWeek) {
               sortedDates.add(date);
            }
         }
      }

      return sortedDates;
   }
}
