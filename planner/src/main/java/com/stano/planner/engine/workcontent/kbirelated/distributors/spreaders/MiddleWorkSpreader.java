package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MiddleWorkSpreader extends AbstractWorkSpreader {

   @Override
   public void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                            GeneratorParameters generatorParameters,
                                            DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                            List<DistributionItem> middleArray) {


      int startingIndex = dateTimeRangeWithPeriodLength.getStartIndex();
      int endingIndex = dateTimeRangeWithPeriodLength.getEndIndex() - 1;

      if (generatorParameters.getPlannerSettings().getLimitShiftToMaxShift()) {
         endingIndex = adjustEndingIndexForLimitMaxShift(generatorParameters, startingIndex, endingIndex);
      }

      int middleIndex = (endingIndex - startingIndex) / 2;
      int periodFront = startingIndex + middleIndex;
      int periodBack = startingIndex + middleIndex + 1;
      boolean moveFront = true;

      while (Numbers.roundRawHours(totalWorkInMinutes) > 0.0) {
         double minutesPerPeriod = (totalWorkInMinutes > dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes()) ? dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes() : totalWorkInMinutes;

         if (moveFront && periodFront >= startingIndex) {
            DistributionItem item = middleArray.get(periodFront--);
            item.addToPeriodValue(minutesPerPeriod);
            if (periodFront < startingIndex) {
               periodFront = startingIndex + middleIndex;
            }
            moveFront = false;
         }
         else if (!moveFront && periodBack <= endingIndex) {
            DistributionItem item = middleArray.get(periodBack++);
            item.addToPeriodValue(minutesPerPeriod);
            if (periodBack > endingIndex) {
               periodBack = startingIndex + middleIndex + 1;
            }
            moveFront = true;
         }

         totalWorkInMinutes -= minutesPerPeriod;
      }

   }

}
