package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.JobLaborData;
import com.unifocus.framework.daterange.DateRange;

import java.util.Collection;
import java.util.List;

public interface JobLaborDataDAO {
   List<JobLaborData> loadForJobsAndDates(Collection<Integer> jobIDs, DateRange dateRange);

   JobLaborData save(JobLaborData jobLaborData);
}
