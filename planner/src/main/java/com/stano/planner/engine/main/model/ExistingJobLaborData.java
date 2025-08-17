package com.stano.planner.engine.main.model;

import com.stano.planner.engine.entities.JobLaborData;
import com.stano.planner.engine.entities.PlanType;

import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ExistingJobLaborData {
   private int jobId;
   private Map<LocalDate, JobLaborData> jobLaborDataByDate = new HashMap<>();

   public ExistingJobLaborData(int jobId, List<JobLaborData> jobLaborDatas) {
      this.jobId = jobId;
      jobLaborDataByDate = jobLaborDatas.stream().collect(Collectors.toMap(JobLaborData::getDate, Function.identity()));
   }

   public Optional<JobLaborData> getJobLaborData(LocalDate date) {
      return Optional.ofNullable(jobLaborDataByDate.get(date));
   }

   public void addJobLaborData(JobLaborData jobLaborData) {
      jobLaborDataByDate.put(jobLaborData.getDate(), jobLaborData);
   }

   public void clearDataForTypes(Collection<PlanType> planTypes) {
      jobLaborDataByDate.values().forEach(jld -> {
         if (planTypes.contains(PlanType.FORECAST)) {
            jld.setForecastHours(null);
         }
         if (planTypes.contains(PlanType.STANDARD)) {
            jld.setStandardHours(null);
         }
      });
   }
}
