package com.stano.planner.engine.workcontent.salaried;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.JobLaborData;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.saver.PlannerSaverFactory;
import com.stano.planner.engine.workcontent.StandardTypeGenerator;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SalariedGenerator implements StandardTypeGenerator {
   @Autowired private SalariedStandardProcessor salariedStandardProcessor;
   @Autowired private PlannerSaverFactory plannerSaverFactory;

   @Override
   public void generate(Assignment job, PlannerModel plannerModel, PlannerSettings plannerSettings) {
      List<JobLaborData> jobLaborDataList = salariedStandardProcessor.processStandards(job, plannerModel, plannerSettings);

      plannerSaverFactory.getPlannerSaver(plannerModel).saveSalariedHours(plannerModel, jobLaborDataList);
   }

   @Override
   public void generate(Assignment job,
                        LocalDate date,
                        PlannerModel plannerModel,
                        PlannerSettings plannerSettings) {
      List<JobLaborData> jobLaborDataList = salariedStandardProcessor.processStandards(job, date, plannerModel, plannerSettings);

      plannerSaverFactory.getPlannerSaver(plannerModel).saveSalariedHours(plannerModel, jobLaborDataList);
   }
}
