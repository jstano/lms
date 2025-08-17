package com.unifocus.watson.server.scheduler.engine.process.projectedhoursreducers;

import com.unifocus.watson.common.enums.ProjectedHoursReductionMethod;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Scope("prototype")
public class ProjectedHoursReducerFactory {

   @Autowired private DefaultProjectedHoursReducer defaultProjectedHoursReducer;
   @Autowired private FlatProjectedHoursReducer flatProjectedHoursReducer;
   @Autowired private PercentProjectedHoursReducer percentProjectedHoursReducer;

   private final Map<ProjectedHoursReductionMethod, ProjectedHoursReducer> projectedHoursReducerMap = new HashMap<ProjectedHoursReductionMethod, ProjectedHoursReducer>();

   public ProjectedHoursReducer getProjectedHoursReducer(JobData jobData) {

      if (projectedHoursReducerMap.isEmpty()) {
         initializePlannedShiftSorterMap(projectedHoursReducerMap);
      }

      Assignment job = jobData.getJob();
      ProjectedHoursReductionMethod projectedHoursReductionMethod = job.getProjectedHoursReductionMethod();

      if (projectedHoursReductionMethod != null) {

         return projectedHoursReducerMap.get(projectedHoursReductionMethod);
      }

      return defaultProjectedHoursReducer;
   }

   private void initializePlannedShiftSorterMap(Map<ProjectedHoursReductionMethod, ProjectedHoursReducer> projectedHoursReducerMap) {

      projectedHoursReducerMap.put(ProjectedHoursReductionMethod.FLAT, flatProjectedHoursReducer);
      projectedHoursReducerMap.put(ProjectedHoursReductionMethod.PERCENT, percentProjectedHoursReducer);
   }
}
