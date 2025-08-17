package com.stano.planner.engine.main.loader.environmentdata;

import com.stano.planner.engine.entities.EnvStat;
import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.EnvironmentData;
import com.stano.planner.engine.main.model.ForecastStructure;
import com.stano.planner.engine.repositories.EnvStatDAO;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class AbstractEnvironmentDataLoader implements EnvironmentDataLoader {
   @Autowired protected EnvStatDAO envStatDAO;

   public void loadEnvironmentData(PlannerModel plannerModel) {
      EnvironmentData environmentData = new EnvironmentData();
      ForecastStructure forecastStructure = plannerModel.getForecastStructure();

      for (EnvStat envStat : envStatDAO.getEnvStatsByKBI(forecastStructure.getKbis(), plannerModel.getDates())) {
         Environment environment = getEnvironment(envStat);

         if (environment != null) {
            environmentData.add(envStat.getKbi(), envStat.getDate(), environment);
         }
      }

      plannerModel.setEnvironmentData(environmentData);
   }

   protected abstract Environment getEnvironment(EnvStat envStat);
}
