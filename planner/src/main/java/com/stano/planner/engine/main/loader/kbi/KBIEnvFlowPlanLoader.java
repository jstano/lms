package com.stano.planner.engine.main.loader.kbi;

import com.stano.planner.engine.entities.FlowPlan;
import com.stano.planner.engine.entities.KBIConfigEnvFlowPlan;
import com.stano.planner.engine.entities.KbiId;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.KBIConfigEnvFlowPlanDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

@Component
public class KBIEnvFlowPlanLoader {
   private final KBIConfigEnvFlowPlanDAO kbiConfigEnvFlowPlanDAO;

   @Autowired
   public KBIEnvFlowPlanLoader(KBIConfigEnvFlowPlanDAO kbiConfigEnvFlowPlanDAO) {
      this.kbiConfigEnvFlowPlanDAO = kbiConfigEnvFlowPlanDAO;
   }

   public void load(PlannerModel plannerModel) {
      int kbiSetId = plannerModel.getStandardSet().getKbiSet().getId();
      List<KBIConfigEnvFlowPlan> kbiConfigEnvFlowPlans = kbiConfigEnvFlowPlanDAO.findAllForKBISet(kbiSetId);
      Map<KbiId, Map<Integer, FlowPlan>> kbiToEnvFlowPlanMap = kbiConfigEnvFlowPlans.stream().collect(groupingBy(efp -> efp.getKbiConfig().getKbi().id(),
                                                                                                                 toMap(efp -> efp.getEnvironment().getId(),
                                                                                                                         KBIConfigEnvFlowPlan::getFlowPlan)));
      plannerModel.setKBIToEnvFlowPlanMap(kbiToEnvFlowPlanMap);
   }
}
