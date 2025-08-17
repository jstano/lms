package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.WorkContent;
import com.unifocus.framework.daterange.DateRange;

import java.util.Collection;
import java.util.List;

public interface WorkContentDAO {
   void clearAllForJobsAndDates(Collection<Integer> jobIDs, DateRange dateRange, Collection<PlanType> planTypes);

   void insertAll(List<WorkContent> workContentList);

   void saveAll(List<WorkContent> workContentList);

   void evictAllWithPreFlush(List<WorkContent> workContents);
}
