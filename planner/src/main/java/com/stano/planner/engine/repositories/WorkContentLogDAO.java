package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.WorkContentLog;
import com.unifocus.framework.daterange.DateRange;

import java.util.Collection;
import java.util.List;

public interface WorkContentLogDAO {
   void clearAllForJobsAndDates(Collection<Integer> jobIDs, DateRange dateRange, Collection<PlanType> planTypes);

   void insertAllAndEvict(List<WorkContentLog> workContentLogList);
}
