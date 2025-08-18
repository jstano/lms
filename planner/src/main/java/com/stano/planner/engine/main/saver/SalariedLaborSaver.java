package com.stano.planner.engine.main.saver;

import com.stano.planner.engine.entities.JobLaborData;
import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.ExistingJobLaborData;
import com.stano.planner.engine.repositories.JobLaborDataDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class SalariedLaborSaver {

   @Autowired private JobLaborDataDAO jobLaborDataDAO;

   public void saveSalariedHours(PlannerModel plannerModel, List<JobLaborData> jobLaborDataListToSave) {

      ExistingJobLaborData existingJobLaborData = plannerModel.getExistingJobLaborData(plannerModel.getCurrentAssignment().getId())
                                                              .orElseGet(() -> new ExistingJobLaborData(plannerModel.getCurrentAssignment().getId(),
                                                                                                        Collections.emptyList()));

      jobLaborDataListToSave.forEach(jld -> {
         JobLaborData jobLaborData = existingJobLaborData.getJobLaborData(jld.getDate()).orElseGet(() -> {
            JobLaborData newData = jobLaborDataDAO.save(createNewJobLaborData(jld));
            existingJobLaborData.addJobLaborData(newData);
            return newData;
         });
         setHoursValueBasedOnMode(plannerModel.getPlannerMode(), jobLaborData, jld.getForecastHours());
      });
   }

   private void setHoursValueBasedOnMode(PlannerMode plannerMode, JobLaborData existingJobLaborData, double hours) {

      if (plannerMode == PlannerMode.PROJECTED) {
         existingJobLaborData.setForecastHours(hours);
      }
      else if (plannerMode == PlannerMode.STANDARD) {
         existingJobLaborData.setStandardHours(hours);
      }
   }

   private JobLaborData createNewJobLaborData(JobLaborData jobLaborDataToSave) {
      return new JobLaborData(jobLaborDataToSave.getJob(),
                              jobLaborDataToSave.getDate(),
                              null,
                              null);
   }
}
