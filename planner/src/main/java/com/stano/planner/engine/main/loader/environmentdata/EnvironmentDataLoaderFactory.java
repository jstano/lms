package com.stano.planner.engine.main.loader.environmentdata;

import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.main.PlannerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class EnvironmentDataLoaderFactory {

   @Autowired private ApplicationContext applicationContext;

   private static final Map<PlannerMode, Class<? extends EnvironmentDataLoader>> environmentDataLoaderMap = createEnvironmentDataLoaderMap();

   public EnvironmentDataLoader getEnvironmentDataLoader(PlannerModel plannerModel) {

      return applicationContext.getBean(environmentDataLoaderMap.get(plannerModel.getPlannerMode()));
   }

   private static Map<PlannerMode, Class<? extends EnvironmentDataLoader>> createEnvironmentDataLoaderMap() {

      Map<PlannerMode, Class<? extends EnvironmentDataLoader>> environmentDataLoaderMap = new HashMap<PlannerMode, Class<? extends EnvironmentDataLoader>>();

      environmentDataLoaderMap.put(PlannerMode.PROJECTED, ForecastEnvironmentDataLoader.class);
      environmentDataLoaderMap.put(PlannerMode.PROJECTED_FORECAST_ONLY, ForecastEnvironmentDataLoader.class);
      environmentDataLoaderMap.put(PlannerMode.RE_PROJECT, ForecastEnvironmentDataLoader.class);
      environmentDataLoaderMap.put(PlannerMode.STANDARD, ActualEnvironmentDataLoader.class);

      return environmentDataLoaderMap;
   }
}
