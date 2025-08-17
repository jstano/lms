package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VaryingWorkSpreader extends AbstractWorkSpreader {

   @Override
   public void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                            GeneratorParameters generatorParameters,
                                            DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                            List<DistributionItem> workArray) {

      int startingIndex = dateTimeRangeWithPeriodLength.getStartIndex();
      int currentIndex = startingIndex;
      int endingIndex = dateTimeRangeWithPeriodLength.getEndIndex();

      // TODO: HACK - need to fix the adjustEndingIndexForLimitMaxShift method
      if (generatorParameters.getPlannerSettings().getLimitShiftToMaxShift() && endingIndex - startingIndex > generatorParameters.getMaxShiftLengthInPeriods()) {
         endingIndex = adjustEndingIndexForLimitMaxShift(generatorParameters, startingIndex, endingIndex) + 1;
      }

      boolean moveForward = true;

      while (Numbers.roundRawHours(totalWorkInMinutes) > 0.0) {
         double minutesPerPeriod = totalWorkInMinutes > dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes() ? dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes() : totalWorkInMinutes;
         DistributionItem item = workArray.get(currentIndex);
         item.addToPeriodValue(Numbers.roundRawHours(minutesPerPeriod));

         totalWorkInMinutes -= minutesPerPeriod;

         if (moveForward) {
            currentIndex++;

            if (currentIndex >= endingIndex) {
               currentIndex--;
               moveForward = false;
            }
         }
         else {
            currentIndex--;

            if (currentIndex < startingIndex) {
               currentIndex++;
               moveForward = true;
            }
         }
      }
   }
}
