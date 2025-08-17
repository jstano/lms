package com.stano.planner.engine.workcontent.simplenonflowed;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.WorkContent;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.saver.PlannerSaver;
import com.stano.planner.engine.main.saver.PlannerSaverFactory;
import com.stano.planner.engine.workcontent.StandardTypeGenerator;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SimpleNonFlowedGenerator implements StandardTypeGenerator {

   @Autowired
   private PlannerSaverFactory plannerSaverFactory;

   @Autowired
   private SimpleNonFlowedStandardsProcessor simpleNonFlowedStandardsProcessor;

   @Autowired
   private PlannedShiftCreator plannedShiftCreator;

   @Override
   public void generate(Assignment job, PlannerModel plannerModel, PlannerSettings plannerSettings) {
      List<WorkContent> workContents = simpleNonFlowedStandardsProcessor.processStandards(job, plannerModel, plannerSettings);

      if (!workContents.isEmpty()) {
         saveResults(plannerModel, workContents);
      }
   }

   @Override
   public void generate(Assignment job,
                        LocalDate date,
                        PlannerModel plannerModel,
                        PlannerSettings plannerSettings) {

      List<WorkContent> workContents = simpleNonFlowedStandardsProcessor.processStandards(job,  date, plannerModel, plannerSettings);

      if (!workContents.isEmpty()) {
         saveResults(plannerModel, workContents);
      }
   }

   private void saveResults(PlannerModel plannerModel, List<WorkContent> workContents) {
      PlannerSaver plannerSaver = plannerSaverFactory.getPlannerSaver(plannerModel);

      plannerSaver.saveWorkContent(plannerModel, workContents);
      plannerSaver.savePlannedShifts(plannerModel, plannedShiftCreator.createPlannedShiftsFromWorkContents(workContents));
   }
}
