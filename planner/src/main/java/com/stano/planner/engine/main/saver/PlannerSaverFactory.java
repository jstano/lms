package com.stano.planner.engine.main.saver;

import com.stano.planner.engine.main.PlannerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PlannerSaverFactory {
   @Autowired private LaborPlannerSaver laborPlannerSaver;

   public PlannerSaver getPlannerSaver(PlannerModel plannerModel) {
      return laborPlannerSaver;
   }
}
