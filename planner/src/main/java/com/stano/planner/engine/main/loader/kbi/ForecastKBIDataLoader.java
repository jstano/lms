package com.stano.planner.engine.main.loader.kbi;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.KBIStat;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.KBIStatDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class ForecastKBIDataLoader extends AbstractKBIDataLoader {

   @Autowired private KBIStatDAO kbiStatDAO;

   @Override
   protected void populateKBIData(List<KBI> kbiList, PlannerModel plannerModel) {
      Map<KBI, Map<LocalDate, Integer>> kbiMap = plannerModel.getKbiMap();

      for (KBIStat kbiStat : kbiStatDAO.getKBIStatsByKBI(kbiList, plannerModel.getDatesForKBILoader())) {
         kbiMap.get(kbiStat.getKbi()).put(kbiStat.getDate(), kbiStat.getAdjValue());
      }
   }
}
