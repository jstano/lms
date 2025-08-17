package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.JobList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class PlannedShiftLoader {

   @Autowired private ForecastPlannedShiftLoader forecastPlannedShiftLoader;
   @Autowired private OriginalProjectedHoursLoader originalProjectedHoursLoader;

   public void loadPlannedShifts(int propertyId, DateRange dateRange, JobList jobList) {

      loadForecastPlannedShifts(propertyId, dateRange, jobList);

      loadOriginalProjectedHours(propertyId, dateRange, jobList);
   }

   private void loadForecastPlannedShifts(int propertyId, DateRange dateRange, JobList jobList) {

      List<PlannedShift> plannedShifts = forecastPlannedShiftLoader.loadForecastPlannedShiftsForJobsAndDates(propertyId, jobList.getJobIDs(), dateRange);

      for (PlannedShift plannedShift : plannedShifts) {

         JobData jobData = jobList.getJobData(plannedShift.getJob());

         jobData.getPlannedShifts().add(plannedShift);
      }
   }

   private void loadOriginalProjectedHours(int propertyId, DateRange dateRange, JobList jobList) {

      List<OriginalProjectedHoursLoader.Results> results = originalProjectedHoursLoader.loadOriginalProjectedHoursByJobAndDate(propertyId, jobList.getJobIDs(),
                                                                                                                               dateRange);

      for (OriginalProjectedHoursLoader.Results result : results) {

         jobList.getJobData(result.getJobID()).getProjectedHours().addHoursToDate(result.getShiftDate(), result.getHours());
      }
   }
}
