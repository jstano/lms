package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.FlowPlan;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.KBILaborConfig;
import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FlowPlanProvider {
   public FlowPlan getFlowPlan(GeneratorParameters generatorParameters, ShiftRelatedStandard shiftRelatedStandard) {
      Optional<FlowPlan> envFlowPlan = getEnvFlowPlan(generatorParameters, shiftRelatedStandard);
      if (envFlowPlan.isPresent()) {
         return envFlowPlan.get();
      }

      FlowPlan flowPlan = shiftRelatedStandard.getFlowPlan();
      if (flowPlan != null) {
         return flowPlan;
      }

      return getKBIFlowPlan(generatorParameters, shiftRelatedStandard);
   }

   private Optional<FlowPlan> getEnvFlowPlan(GeneratorParameters generatorParameters, ShiftRelatedStandard shiftRelatedStandard) {
      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      KBI kbi = shiftRelatedStandard.getKbi();
      Environment environment = plannerModel.getEnvironmentData().getEnvironmentForKBIAndDate(kbi, generatorParameters.getShiftDate());
      if (environment != null) {
         return plannerModel.getEnvFlowPlanForKBIAndEnvironment(kbi.getId(), environment.getId());
      }
      return Optional.empty();
   }

   private FlowPlan getKBIFlowPlan(GeneratorParameters generatorParameters, ShiftRelatedStandard shiftRelatedStandard) {
      Optional<KBILaborConfig> kbiLaborConfig = generatorParameters.getPlannerModel().getKBILaborConfigForKBI(shiftRelatedStandard.getKbi().getId());
      if (kbiLaborConfig.isPresent()) {
         if (generatorParameters.getPlannerModel().getPlannerMode() == PlannerMode.STANDARD) {
            return kbiLaborConfig.get().getActFlowPlan();
         }
         return kbiLaborConfig.get().getFlowPlan();
      }
      return null;
   }
}
