package com.stano.planner.engine.main.loader.kbi;

import com.stano.planner.engine.entities.KBILaborConfig;
import com.stano.planner.engine.entities.KbiId;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.KBILaborConfigDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static java.util.stream.Collectors.toMap;

@Component
public class KBILaborConfigLoader {

   private final KBILaborConfigDAO kbiLaborConfigDAO;

   @Autowired
   public KBILaborConfigLoader(KBILaborConfigDAO kbiLaborConfigDAO) {
      this.kbiLaborConfigDAO = kbiLaborConfigDAO;
   }

   public void load(PlannerModel plannerModel) {
      int kbiSetId = plannerModel.getStandardSet().getKbiSet().getId();
      List<KBILaborConfig> kbiLaborConfigs = kbiLaborConfigDAO.findAllForKBISet(kbiSetId);
      Map<KbiId, KBILaborConfig> kbiToKBILaborConfigMap = kbiLaborConfigs.stream().collect(toMap(klc -> klc.getKbi().id(), Function.identity()));
      plannerModel.setKBIToKBILaborConfigMap(kbiToKBILaborConfigMap);
   }
}
