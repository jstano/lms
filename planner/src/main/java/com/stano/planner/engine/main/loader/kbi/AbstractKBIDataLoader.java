package com.stano.planner.engine.main.loader.kbi;


import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.main.PlannerModel;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractKBIDataLoader implements KBIDataLoader {

   @Override
   public void loadKBIData(PlannerModel plannerModel) {

      Map<KBI, Map<LocalDate, Integer>> kbiMap = plannerModel.getKbiMap();

      List<KBI> kbis = plannerModel.getForecastStructure().getKbis();

      for (KBI kbi : kbis) {
         kbiMap.put(kbi, new HashMap<LocalDate, Integer>());
      }

      populateKBIData(kbis, plannerModel);
   }

   protected abstract void populateKBIData(List<KBI> kbiList, PlannerModel plannerModel);
}
