package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders;

import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;

public abstract class AbstractWorkSpreader implements WorkSpreader {

   protected int adjustEndingIndexForLimitMaxShift(final GeneratorParameters generatorParameters,
                                                   final int startingIndex,
                                                   final int endingIndex) {

      int maxShiftInPeriods = generatorParameters.getMaxShiftLengthInPeriods();

      if (endingIndex - startingIndex >= maxShiftInPeriods) {
         return (startingIndex + maxShiftInPeriods) - 1;
      }

      return endingIndex;
   }
}
