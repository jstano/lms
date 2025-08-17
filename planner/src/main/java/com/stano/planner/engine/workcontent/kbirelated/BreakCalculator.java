package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.BreakSpreader;
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedCalculationResult;
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedCalculator;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BreakCalculator {

   @Autowired
   private SimpleNonFlowedCalculator simpleNonFlowedCalculator;
   @Autowired
   private DistributionItemListCreator distributionItemListCreator;
   @Autowired
   private BreakSpreader breakSpreader;

   public List<DistributionItem> handleBreaks(GeneratorParameters generatorParameters, List<DistributionItem> existingWorkMinutesPerPeriod) {

      DateTimeRangeWithPeriodLength shiftDateRange = generatorParameters.getShiftDateRange();
      List<DistributionItem> resultArray = distributionItemListCreator.createArray(shiftDateRange);

      int totalExistingWork = sumWork(existingWorkMinutesPerPeriod);
      if (totalExistingWork > 0) {
         SimpleNonFlowedCalculationResult results = simpleNonFlowedCalculator.calculate(generatorParameters, totalExistingWork);

         breakSpreader.populateArrayWithWorkMinutes(Numbers.round(results.getWorkHoursToCoverBreaks() * DateTimeConstants.MINUTES_PER_HOUR),
                                                    generatorParameters, shiftDateRange, resultArray, existingWorkMinutesPerPeriod);
      }
      return resultArray;
   }

   private int sumWork(List<DistributionItem> minutesPerPeriod) {

      return Numbers.round(minutesPerPeriod.stream().mapToDouble(DistributionItem::getValuePerPeriod).sum());
   }
}
