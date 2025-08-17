package com.stano.planner.engine.main.loader.kbi;

import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.main.PlannerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class KBIDataLoaderFactory {

   private static final Map<PlannerMode, Class<? extends KBIDataLoader>> kbiDataLoaderMap = createKBIDataLoaderMap();

   @Autowired private ApplicationContext applicationContext;

   public KBIDataLoader getKBIDataLoader(PlannerModel plannerModel) {

      return applicationContext.getBean(kbiDataLoaderMap.get(plannerModel.getPlannerMode()));
   }

   private static Map<PlannerMode, Class<? extends KBIDataLoader>> createKBIDataLoaderMap() {

      Map<PlannerMode, Class<? extends KBIDataLoader>> map = new HashMap<PlannerMode, Class<? extends KBIDataLoader>>();

      map.put(PlannerMode.PROJECTED, ForecastKBIDataLoader.class);
      map.put(PlannerMode.PROJECTED_FORECAST_ONLY, ForecastKBIDataLoader.class);
      map.put(PlannerMode.RE_PROJECT, ForecastKBIDataLoader.class);
      map.put(PlannerMode.STANDARD, ActualKBIDataLoader.class);

      return map;
   }
}
