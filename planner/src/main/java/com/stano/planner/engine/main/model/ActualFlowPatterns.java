package com.stano.planner.engine.main.model;

import com.stano.planner.engine.entities.FlowPattern;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ActualFlowPatterns {

   private final Map<Integer, Map<LocalDate, FlowPattern>> actualFlowPatterns;

   public ActualFlowPatterns() {
      this.actualFlowPatterns = new HashMap<>();
   }

   public ActualFlowPatterns(Map<Integer, Map<LocalDate, FlowPattern>> actualFlowPatterns) {
      this.actualFlowPatterns = actualFlowPatterns;
   }

   public Optional<FlowPattern> getActualFlowPatternForDate(int flowPatternID, LocalDate date) {

      Map<LocalDate, FlowPattern> actualFlowPatternByDate = actualFlowPatterns.get(flowPatternID);
      if (actualFlowPatternByDate != null) {
         return Optional.ofNullable(actualFlowPatternByDate.get(date));
      }
      return Optional.empty();
   }
}
