package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EvenWorkSpreader extends AbstractWorkSpreader {

   @Override
   public void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                            GeneratorParameters generatorParameters,
                                            DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                            List<DistributionItem> middleArray) {

      int startingIndex = dateTimeRangeWithPeriodLength.getStartIndex();
      int endingIndex = (dateTimeRangeWithPeriodLength.getEndIndex());
      int currentIndex = startingIndex;

      // TODO: HACK - need to fix the adjustEndingIndexForLimitMaxShift method - ending index in this class implemneted differently from the other spreaders.
      if (generatorParameters.getPlannerSettings().getLimitShiftToMaxShift() && endingIndex - startingIndex > generatorParameters.getMaxShiftLengthInPeriods()) {
         endingIndex = adjustEndingIndexForLimitMaxShift(generatorParameters, startingIndex, endingIndex) + 1;
      }

      int shiftPeriodCount = endingIndex - startingIndex;
      double minutesPerPeriod = Numbers.roundRawHours(totalWorkInMinutes / shiftPeriodCount);

      for (int counter = 0; counter < shiftPeriodCount; counter++) {
         DistributionItem item = middleArray.get(currentIndex++);
         item.addToPeriodValue(minutesPerPeriod);
      }
   }
}
