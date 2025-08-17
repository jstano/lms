package com.stano.planner.engine.workcontent.none;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.StandardTypeGenerator;
import java.time.LocalDate;

public class NoneGenerator implements StandardTypeGenerator {

   @Override
   public void generate(Assignment job, PlannerModel plannerModel, PlannerSettings plannerSettings) {
   }

   @Override
   public void generate(Assignment job,
                        LocalDate date,
                        PlannerModel plannerModel,
                        PlannerSettings plannerSettings) {
   }
}
