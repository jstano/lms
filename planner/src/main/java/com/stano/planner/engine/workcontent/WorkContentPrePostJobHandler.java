package com.stano.planner.engine.workcontent;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.main.PlannerModel;

public interface WorkContentPrePostJobHandler {

   void clearDataForJob(PlannerModel plannerModel, Assignment job);

   void preGenerateJob(PlannerModel plannerModel, Assignment job);

   void postGenerateJob(PlannerModel plannerModel, Assignment job);
}
