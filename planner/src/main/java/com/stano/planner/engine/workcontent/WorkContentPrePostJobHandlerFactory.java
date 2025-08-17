package com.stano.planner.engine.workcontent;

import com.stano.planner.engine.main.PlannerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class WorkContentPrePostJobHandlerFactory {

   @Autowired private LaborWorkContentPrePostJobHandler laborWorkContentPrePostJobHandler;

   public WorkContentPrePostJobHandler getWorkContentPrePostJobHandler(PlannerModel plannerModel) {

      switch (plannerModel.getPlannerMode()) {
         case PROJECTED:
         case RE_PROJECT:
         case STANDARD:
         default:
            return laborWorkContentPrePostJobHandler;
      }
   }
}
