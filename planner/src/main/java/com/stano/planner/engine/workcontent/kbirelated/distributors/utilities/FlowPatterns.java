package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.FlowPattern;

import java.util.Optional;

public class FlowPatterns {

   private final Optional<FlowPattern> flowPattern;
   private final Integer flowPatternIdUsedForActualData;
   private final Optional<FlowPattern> nextDayFlowPattern;
   private final Integer flowPatternIdUsedForNextDayActualData;

   public FlowPatterns(Optional<FlowPattern> flowPattern,
                       Integer flowPatternIdUsedForActualData,
                       Optional<FlowPattern> nextDayFlowPattern,
                       Integer flowPatternIdUsedForNextDayActualData) {

      this.flowPattern = flowPattern;
      this.flowPatternIdUsedForActualData = flowPatternIdUsedForActualData;
      this.nextDayFlowPattern = nextDayFlowPattern;
      this.flowPatternIdUsedForNextDayActualData = flowPatternIdUsedForNextDayActualData;
   }

   public Optional<FlowPattern> getFlowPattern() {

      return flowPattern;
   }
   public Integer getFlowPatternIdUsedForActualData() {

      return flowPatternIdUsedForActualData;
   }

   public Optional<FlowPattern> getNextDayFlowPattern() {

      return nextDayFlowPattern;
   }

   public Integer getFlowPatternIdUsedForNextDayActualData() {

      return flowPatternIdUsedForNextDayActualData;
   }
}
