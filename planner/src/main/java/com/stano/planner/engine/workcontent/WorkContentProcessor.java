package com.stano.planner.engine.workcontent;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.StandardType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.generator.StandardTypeGeneratorFactory;
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter;
import com.stano.planner.util.Progress;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WorkContentProcessor {

   @Autowired private StandardTypeGeneratorFactory standardTypeGeneratorFactory;

   private EffectiveDateFilter effectiveDateFilter = new EffectiveDateFilter();

   public void process(PlannerModel plannerModel, WorkContentPrePostJobHandler workContentPrePostJobHandler) {

      List<Assignment> jobs = plannerModel.getLaborStructure().getJobs();
      Progress progress = plannerModel.getProgress();
      progress.setNumberSteps(jobs.size() + 1);
      for (Assignment job : jobs) {
         plannerModel.setCurrentAssignment(job);
         progress.setMessage(String.format("Processing job %d", job.getFullName()));
         progress.incrementCurrentStep();

         workContentPrePostJobHandler.clearDataForJob(plannerModel, job);
         workContentPrePostJobHandler.preGenerateJob(plannerModel, job);

         generateStandardsForAssignment(plannerModel, job);

         workContentPrePostJobHandler.postGenerateJob(plannerModel, job);
      }
   }

   private void generateStandardsForAssignment(PlannerModel plannerModel, Assignment assignment) {

      generateStandards(plannerModel, assignment);
      generateStandardsForChildren(plannerModel, assignment);
   }

   private void generateStandards(PlannerModel plannerModel, Assignment assignment) {

      if (plannerModel.isDynamicStandardSetsMode()) {
         generateStandardsForDynamicStandardSets(plannerModel, assignment);
      }
      else {
         generateStandardsForFixedStandardSet(plannerModel, assignment);
      }
   }

   private void generateStandardsForFixedStandardSet(PlannerModel plannerModel, Assignment assignment) {

      PlannerSettings plannerSettings = plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment, plannerModel.getStandardSet());
      StandardTypeGenerator generator = standardTypeGeneratorFactory.getGenerator(determineStandardType(plannerModel, plannerSettings));
      generator.generate(assignment, plannerModel, plannerSettings);

   }

   private void generateStandardsForDynamicStandardSets(PlannerModel plannerModel, Assignment assignment) {

      plannerModel.getDates().getDates().forEach(date -> {
         PlannerSettings plannerSettings = plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment,
                                                                                                         plannerModel.getStandardSetForDate(date));
         if (effectiveDateFilter.isEffective(plannerSettings, date)) {
            StandardTypeGenerator generator = standardTypeGeneratorFactory.getGenerator(determineStandardType(plannerModel, plannerSettings));
            generator.generate(assignment, date, plannerModel, plannerSettings);
         }
      });
   }

   private StandardType determineStandardType(PlannerModel plannerModel, PlannerSettings plannerSettings) {
      return plannerSettings.getStandardType();
   }

   private void generateStandardsForChildren(PlannerModel plannerModel, Assignment assignment) {
      for (Assignment childAssignment : assignment.getAssignments()) {
         generateStandardsForAssignment(plannerModel, childAssignment);
      }
   }
}
