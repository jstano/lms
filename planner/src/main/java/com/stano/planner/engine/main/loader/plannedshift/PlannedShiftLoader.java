package com.stano.planner.engine.main.loader.plannedshift;

import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.PlannedShiftDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PlannedShiftLoader {

   @Autowired private PlannedShiftDAO plannedShiftDAO;

   public void load(PlannerModel plannerModel) {

//      if (plannerModel.getPlannerMode() == PlannerMode.PROJECTED || plannerModel.getPlannerMode() == PlannerMode.PROJECTED_FORECAST_ONLY) {
//         loadScheduled(plannerModel);
//      }
   }

//   private void loadScheduled(PlannerModel plannerModel) {
//
//      plannerModel.setScheduledPlannedShifts(plannedShiftDAO
//                                                .loadScheduledPlannedShiftsForJobsAndDates(plannerModel.getProperty(),
//                                                                                           plannerModel.getLaborStructure().getJobIds(),
//                                                                                           ArbitraryDateRange.of(plannerModel.getExistingShiftsLoadStartDate(),
//                                                                                                                 plannerModel.getExtendedEndDate())));
//   }
}
