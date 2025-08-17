package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;

import java.util.List;

public interface Distributor {

   List<DistributionItem> distribute(double workInMinutes, ShiftRelatedStandard shiftRelatedStandard, GeneratorParameters generatorParameters);

   default List<DistributionItem> distribute(double workInMinutes, GeneratorParameters generatorParameters) {

      return distribute(workInMinutes, null, generatorParameters);
   }
}
