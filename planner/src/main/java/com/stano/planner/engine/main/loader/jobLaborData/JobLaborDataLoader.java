package com.stano.planner.engine.main.loader.jobLaborData;

import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.ExistingJobLaborData;
import com.stano.planner.engine.repositories.JobLaborDataDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class JobLaborDataLoader {
   @Autowired
   private JobLaborDataDAO jobLaborDataDAO;

   public void load(PlannerModel plannerModel) {
      plannerModel.setExistingJobLaborDataByJobId(jobLaborDataDAO.loadForJobsAndDates(plannerModel.getLaborStructure().getJobIds(),
                                                                                      plannerModel.getDates())
                                                                 .stream()
                                                                 .collect(Collectors.groupingBy(jld -> jld.getJob().getId(),
                                                                                                Collectors.collectingAndThen(Collectors.toList(),
                                                                                                                             jlds -> new ExistingJobLaborData(jlds.get(0).getId(),
                                                                                                                                                              jlds)))));
   }
}
