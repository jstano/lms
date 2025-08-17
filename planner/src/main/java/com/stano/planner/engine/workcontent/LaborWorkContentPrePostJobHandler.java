package com.stano.planner.engine.workcontent;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.main.PlannerModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class LaborWorkContentPrePostJobHandler implements WorkContentPrePostJobHandler {

//   @Autowired private StandardSetsUtilizedLogCommandAPI standardSetsUtilizedLogCommandAPI;

   @Override
   public void clearDataForJob(PlannerModel plannerModel, Assignment job) {
      plannerModel.clearStandardSetUtilizedLogs();
   }

   @Override
   public void preGenerateJob(PlannerModel plannerModel, Assignment job) {

   }

   @Override
   public void postGenerateJob(PlannerModel plannerModel, Assignment job) {

//      if (!plannerModel.getStandardSetUtilizedLog().isEmpty()) {
//         standardSetsUtilizedLogCommandAPI.saveStandardSetUtilizedLogs(plannerModel.getStandardSetUtilizedLog());
//      }
   }
}
