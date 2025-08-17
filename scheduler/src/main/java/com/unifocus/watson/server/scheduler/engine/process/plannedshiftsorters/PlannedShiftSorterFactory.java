package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.watson.common.enums.PlannedShiftSortingMethod;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Scope("prototype")
public class PlannedShiftSorterFactory {

   @Autowired private DefaultPlannedShiftSorter defaultPlannedShiftSorter;
   @Autowired private DayOfWeekPlannedShiftSorter dayOfWeekPlannedShiftSorter;
   @Autowired private CascadePlannedShiftSorter cascadePlannedShiftSorter;
   @Autowired private ModifiedPeakPlannedShiftSorter modifiedPeakPlannedShiftSorter;
   @Autowired private PeakPlannedShiftSorter peakPlannedShiftSorter;

   private final Map<PlannedShiftSortingMethod, PlannedShiftSorter> plannedShiftSorterMap = new HashMap<PlannedShiftSortingMethod, PlannedShiftSorter>();

   public PlannedShiftSorter getPlannedShiftSorter(JobData jobData) {

      if (plannedShiftSorterMap.isEmpty()) {
         initializePlannedShiftSorterMap(plannedShiftSorterMap);
      }

      Assignment job = jobData.getJob();

      if (job.getPlannedShiftSortingMethod() != null) {

         return plannedShiftSorterMap.get(jobData.getJob().getPlannedShiftSortingMethod());
      }

      return defaultPlannedShiftSorter;
   }

   private void initializePlannedShiftSorterMap(Map<PlannedShiftSortingMethod, PlannedShiftSorter> plannedShiftSorterMap) {

      plannedShiftSorterMap.put(PlannedShiftSortingMethod.BY_DAY, dayOfWeekPlannedShiftSorter);
      plannedShiftSorterMap.put(PlannedShiftSortingMethod.CASCADE, cascadePlannedShiftSorter);
      plannedShiftSorterMap.put(PlannedShiftSortingMethod.MODIFIED_PEAK, modifiedPeakPlannedShiftSorter);
      plannedShiftSorterMap.put(PlannedShiftSortingMethod.PEAK, peakPlannedShiftSorter);
   }
}
