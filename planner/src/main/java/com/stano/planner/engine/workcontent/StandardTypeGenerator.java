package com.stano.planner.engine.workcontent;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.main.PlannerModel;
import java.time.LocalDate;

public interface StandardTypeGenerator {

   void generate(Assignment job, PlannerModel plannerModel, PlannerSettings plannerSettings);
   void generate(Assignment job, LocalDate date, PlannerModel plannerModel, PlannerSettings plannerSettings);
}
