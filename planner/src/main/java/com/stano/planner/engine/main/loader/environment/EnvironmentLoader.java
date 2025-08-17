package com.stano.planner.engine.main.loader.environment;

import com.stano.planner.engine.main.GenerateLaborDTO;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.EnvironmentDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class EnvironmentLoader {
   @Autowired private EnvironmentDAO environmentDAO;

   public void load(GenerateLaborDTO generateLaborDTO, PlannerModel plannerModel) {
      plannerModel.setEnvironments(environmentDAO.getEnvironments(plannerModel.getProperty()));
   }
}
