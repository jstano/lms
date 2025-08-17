package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.WorkSpreader;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NonFlowedWorkDistributor implements Distributor {

   @Autowired private DistributionItemListCreator distributionItemListCreator;

   private final WorkSpreader workSpreader;

   public NonFlowedWorkDistributor(WorkSpreader workSpreader) {

      this.workSpreader = workSpreader;
   }

   @Override
   public List<DistributionItem> distribute(double workInMinutes,
                                            ShiftRelatedStandard shiftRelatedStandard,
                                            GeneratorParameters generatorParameters) {

      DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength = generatorParameters.getShiftDateRange();

      List<DistributionItem> beginningArray = distributionItemListCreator.createArray(generatorParameters);

      workSpreader.populateArrayWithWorkMinutes(workInMinutes, generatorParameters, dateTimeRangeWithPeriodLength, beginningArray);

      return beginningArray;
   }
}
