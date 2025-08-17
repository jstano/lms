package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.saver.LaborPlannerSaver;
import com.stano.planner.engine.main.saver.PlannerSaver;
import com.stano.planner.engine.main.saver.PlannerSaverFactory;
import com.stano.planner.engine.workcontent.StandardTypeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class KBIRelatedGenerator implements StandardTypeGenerator {

   @Autowired private KbiRelatedStandardsProcessor kbiRelatedStandardsProcessor;
   @Autowired private PlannerSaverFactory plannerSaverFactory;

   @Override
   public void generate(Assignment job, PlannerModel plannerModel, PlannerSettings plannerSettings) {

      kbiRelatedStandardsProcessor.processShiftDates(job, plannerModel, plannerSettings);

      saveResults(plannerModel);
   }

   @Override
   public void generate(Assignment job, LocalDate date, PlannerModel plannerModel, PlannerSettings plannerSettings) {

      kbiRelatedStandardsProcessor.processSingleShiftDate(job, date, plannerModel, plannerSettings);

      saveResults(plannerModel);
   }

   private void saveResults(PlannerModel plannerModel) {

      PlannerSaver plannerSaver = plannerSaverFactory.getPlannerSaver(plannerModel);
      KbiRelatedResults kbiRelatedResults = plannerModel.getKbiRelatedResults();

      plannerSaver.saveWorkContent(plannerModel, kbiRelatedResults.getWorkContents());
      plannerSaver.savePlannedShifts(plannerModel, kbiRelatedResults.getPlannedShifts());

      if (plannerModel.isLogCalculations()) {
         plannerSaver.saveWorkContentLogs(plannerModel);
      }

      kbiRelatedResults.clear();

      if (plannerSaver instanceof LaborPlannerSaver) {
         ((LaborPlannerSaver)plannerSaver).checkForBulkEvict();
      }
   }
}
