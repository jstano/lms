package com.stano.planner.engine.main.saver;

import com.stano.planner.engine.main.PlannerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class ClearDataServiceFactory {

   @Autowired private ApplicationContext applicationContext;

   public ClearDataService getClearDataService(PlannerModel plannerModel) {

      switch (plannerModel.getPlannerMode()) {

         case PROJECTED:
         case RE_PROJECT:
         case STANDARD:
            return applicationContext.getBean(LaborClearDataService.class);

         default:
            return null;
      }
   }
}
