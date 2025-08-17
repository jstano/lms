package com.stano.planner.engine.main.loader.queryapis;

import java.util.Collections;
import java.util.List;

public class StandardSetDynamicRangesDTO {
   private final List<StandardSetDynamicRangeDTO> standardSetDynamicRanges;

   public StandardSetDynamicRangesDTO(List<StandardSetDynamicRangeDTO> standardSetDynamicRanges) {
      this.standardSetDynamicRanges = standardSetDynamicRanges;
   }

   public List<StandardSetDynamicRangeDTO> getStandardSetDynamicRanges() {
      return Collections.unmodifiableList(standardSetDynamicRanges);
   }
}
