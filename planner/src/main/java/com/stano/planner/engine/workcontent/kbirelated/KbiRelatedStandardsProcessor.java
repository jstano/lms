package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class KbiRelatedStandardsProcessor {

   @Autowired private EffectiveDateFilter effectiveDateFilter;
   @Autowired private KbiRelatedStandardsProcessorForDate kbiRelatedStandardsProcessorForDate;

   public void processShiftDates(Assignment assignment, PlannerModel plannerModel, PlannerSettings plannerSettings) {

      for (LocalDate shiftDate : effectiveDateFilter.getEffectiveDates(plannerSettings, plannerModel.getDates())) {

         kbiRelatedStandardsProcessorForDate.processStandardsForDate(assignment,
                                                                     plannerModel,
                                                                     plannerSettings,
                                                                     shiftDate,
                                                                     plannerModel.getStandardSet());
      }
   }

   public void processSingleShiftDate(Assignment assignment, LocalDate shiftDate, PlannerModel plannerModel, PlannerSettings plannerSettings) {

      kbiRelatedStandardsProcessorForDate.processStandardsForDate(assignment,
                                                                  plannerModel,
                                                                  plannerSettings,
                                                                  shiftDate,
                                                                  plannerModel.getStandardSetForDate(shiftDate));
   }
}

