package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.tbx.core.TDouble;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * determine the day order by sorting the days by projected
 * hours, where the highest day is first and the lowest day
 * is last. ties retain their original order
 */
@Component
@Scope("prototype")
public class PeakPlannedShiftSorter extends AbstractByDayPlannedShiftSorter {

   @Override
   protected List<LocalDate> sortDates(final ScheduleModel scheduleModel, final JobData jobData) {

      List<LocalDate> peakDates = scheduleModel.getDateRange().getDates();

      Collections.sort(peakDates, new Comparator<LocalDate>() {
         @Override
         public int compare(LocalDate date1, LocalDate date2) {

            int projectedHours1 = TDouble.round(jobData.getProjectedHours().getHoursForDate(date1));
            int projectedHours2 = TDouble.round(jobData.getProjectedHours().getHoursForDate(date2));

            // we want to sort highest to lowest
            return projectedHours2 - projectedHours1;
         }
      });

      return peakDates;
   }
}
