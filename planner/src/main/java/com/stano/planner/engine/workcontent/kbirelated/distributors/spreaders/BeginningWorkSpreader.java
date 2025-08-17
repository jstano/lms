package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class BeginningWorkSpreader extends AbstractWorkSpreader {

   @Override
   public void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                            GeneratorParameters generatorParameters,
                                            DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                            List<DistributionItem> beginningArray) {

      int startingIndex = dateTimeRangeWithPeriodLength.getStartIndex();
      int currentIndex = startingIndex;
      int endingIndex = dateTimeRangeWithPeriodLength.getEndIndex() - 1;

      if (generatorParameters.getPlannerSettings().getLimitShiftToMaxShift()) {
         endingIndex = adjustEndingIndexForLimitMaxShift(generatorParameters, startingIndex, endingIndex);
      }

      while (Numbers.roundRawHours(totalWorkInMinutes) > 0.0) {
         double minutesPerPeriod = (totalWorkInMinutes > dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes()) ? dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes() : totalWorkInMinutes;
         DistributionItem item = beginningArray.get(currentIndex++);

         item.addToPeriodValue(Numbers.roundRawHours(minutesPerPeriod));

         totalWorkInMinutes -= minutesPerPeriod;

         if (currentIndex > endingIndex) {
            currentIndex = startingIndex;
         }
      }
   }
}
