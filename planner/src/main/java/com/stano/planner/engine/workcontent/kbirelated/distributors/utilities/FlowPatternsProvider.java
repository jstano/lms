package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.entities.FlowPlan;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.main.PlannerModel;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Optional;

@Component
public class FlowPatternsProvider {

   public FlowPatterns getFlowPatterns(PlannerModel plannerModel, FlowPlan flowPlan, KBI kbi, LocalDate shiftDate) {

      FlowPatternResults todayFlowPattern = getFlowPatternForDate(plannerModel, flowPlan, kbi, shiftDate);
      FlowPatternResults nextDayFlowPattern = getFlowPatternForDate(plannerModel, flowPlan, kbi, shiftDate.plusDays(1));

      return new FlowPatterns(todayFlowPattern.flowPattern,
                              todayFlowPattern.flowPatternIdUsedForActualData,
                              nextDayFlowPattern.flowPattern,
                              nextDayFlowPattern.flowPatternIdUsedForActualData);
   }

   private FlowPatternResults getFlowPatternForDate(PlannerModel plannerModel, FlowPlan flowPlan, KBI kbi, LocalDate shiftDate) {

      FlowPattern baseFlowPattern = flowPlan.getFlowPatternByDate(shiftDate);
      Optional<FlowPattern> tempFlowPattern = plannerModel.getTempFlowPatternForKBIAndDate(kbi, shiftDate);
      FlowPattern flowPattern = tempFlowPattern.isPresent() ? tempFlowPattern.get() : baseFlowPattern;
      if (flowPattern != null && shouldUseActualFlowPatterns(plannerModel)) {
         return new FlowPatternResults(Optional.of(plannerModel.getActualFlowPatterns()
                                                               .getActualFlowPatternForDate(baseFlowPattern.getId(), shiftDate)
                                                               .orElse(flowPattern)),
                                    plannerModel.getActualFlowPatterns()
                                                .getActualFlowPatternForDate(baseFlowPattern.getId(), shiftDate)
                                                .isPresent() ? baseFlowPattern.getId() : null
         );
      }
      return new FlowPatternResults(Optional.ofNullable(flowPattern), null);
   }

   private boolean shouldUseActualFlowPatterns(PlannerModel plannerModel) {

      return plannerModel.getPlannerMode() == PlannerMode.STANDARD && plannerModel.getProperty().isUseActualFlowsForStandardHours();
   }

   class FlowPatternResults {

      public Optional<FlowPattern> flowPattern;
      public Integer flowPatternIdUsedForActualData;

      public FlowPatternResults(Optional<FlowPattern> flowPattern, Integer flowPatternIdUsedForActualData) {

         this.flowPattern = flowPattern;
         this.flowPatternIdUsedForActualData = flowPatternIdUsedForActualData;
      }
   }
}
