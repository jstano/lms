package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;

import java.util.List;

public interface WorkSpreader {

   void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                     GeneratorParameters generatorParameters,
                                     DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                     List<DistributionItem> beginningArray);

   default void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                             GeneratorParameters generatorParameters,
                                             DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                             List<DistributionItem> beginningArray,
                                             List<DistributionItem> existingWork) {
   }
}
