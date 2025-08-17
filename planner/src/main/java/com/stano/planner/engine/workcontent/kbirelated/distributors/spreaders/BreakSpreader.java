package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.apache.commons.math.util.MathUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;

@Component
public class BreakSpreader extends AbstractWorkSpreader {

   @Autowired
   private BeginningWorkSpreader beginningWorkSpreader;
   @Autowired
   private MiddleWorkSpreader middleWorkSpreader;
   @Autowired
   private EndingWorkSpreader endingWorkSpreader;
   @Autowired
   private EvenWorkSpreader evenWorkSpreader;

   @Override
   public void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                            GeneratorParameters generatorParameters,
                                            DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                            List<DistributionItem> beginningArray) {

      populateArrayWithWorkMinutes(totalWorkInMinutes, generatorParameters, dateTimeRangeWithPeriodLength, beginningArray, Collections.emptyList());
   }

   @Override
   public void populateArrayWithWorkMinutes(double totalWorkInMinutes,
                                            GeneratorParameters generatorParameters,
                                            DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                            List<DistributionItem> beginningArray,
                                            List<DistributionItem> existingWork) {

      double remainingMinutes = totalWorkInMinutes;
      if (existingWorkContainsWork(existingWork)) {
         remainingMinutes = fillWorkIntoEndOfShift(totalWorkInMinutes,
                                                   generatorParameters,
                                                   dateTimeRangeWithPeriodLength,
                                                   beginningArray,
                                                   existingWork);
      }

      if (!MathUtils.equals(remainingMinutes, 0, 1) ) {
         spreadRemainingWork(remainingMinutes, generatorParameters, dateTimeRangeWithPeriodLength, beginningArray);
      }
   }

   private boolean existingWorkContainsWork(List<DistributionItem> existingWork) {
      return !existingWork.isEmpty() && existingWork.stream().anyMatch(di -> di.getValuePerPeriod() > 0);
   }

   private double fillWorkIntoEndOfShift(double totalWorkInMinutes,
                                      GeneratorParameters generatorParameters,
                                      DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                      List<DistributionItem> beginningArray,
                                      List<DistributionItem> existingWork) {

      int periodLength = dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes();
      int startingIndex = dateTimeRangeWithPeriodLength.getStartIndex();
      int endingIndex = dateTimeRangeWithPeriodLength.getEndIndex() - 1;
      if (generatorParameters.getPlannerSettings().getLimitShiftToMaxShift()) {
         endingIndex = adjustEndingIndexForLimitMaxShift(generatorParameters, startingIndex, endingIndex);
      }

      int maxNumberOfShifts = calcMaxNumberOfShifts(existingWork, generatorParameters).orElse(1);
      int[] numberOfOpenShiftsByPeriodIndex = calculateOpenShiftsByPeriodIndex(existingWork,
                                                                               generatorParameters,
                                                                               maxNumberOfShifts,
                                                                               startingIndex,
                                                                               endingIndex);

      double remainingMinutes = totalWorkInMinutes;

      if (numberOfOpenShiftsByPeriodIndex[endingIndex] > 0) {
         for (int i = startingIndex; i <= endingIndex && remainingMinutes > 0; i++) {
            if (numberOfOpenShiftsByPeriodIndex[i] > 0) {
               int maxAllocation = periodLength * numberOfOpenShiftsByPeriodIndex[i];
               double allocation = maxAllocation > remainingMinutes ? remainingMinutes : maxAllocation;
               beginningArray.get(i).addToPeriodValue(allocation);
               remainingMinutes -= allocation;
            }
         }
      }
      return remainingMinutes;
   }

   private OptionalInt calcMaxNumberOfShifts(List<DistributionItem> existingWork, GeneratorParameters generatorParameters) {
      return existingWork.stream()
                         .mapToInt(di -> calculateNumberOfRoundedShifts(di.getValuePerPeriod(), generatorParameters))
                         .max();
   }

   private int[] calculateOpenShiftsByPeriodIndex(List<DistributionItem> existingWork,
                                                                  GeneratorParameters generatorParameters,
                                                                  int maxNumberOfShifts,
                                                                  int startingIndex,
                                                                  int endingIndex) {

      int[] openShiftsForBreakTime = new int[endingIndex + 1];
      int previousOpenShifts = maxNumberOfShifts;

      for (int i = endingIndex; i > startingIndex; i--) {
         int openShiftsInPeriod = maxNumberOfShifts - calculateNumberOfRoundedShifts(existingWork.get(i).getValuePerPeriod(), generatorParameters);
         if (openShiftsInPeriod == 0) {
            break;
         }
         openShiftsForBreakTime[i] = openShiftsInPeriod < previousOpenShifts ? openShiftsInPeriod : previousOpenShifts;
         previousOpenShifts = openShiftsForBreakTime[i];
         }
      return openShiftsForBreakTime;
   }

   private void spreadRemainingWork(double totalWorkInMinutes,
                                    GeneratorParameters generatorParameters,
                                    DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength,
                                    List<DistributionItem> beginingArray) {

      switch (generatorParameters.getPlannerSettings().getDefaultNonFlowedDistributionMethod()) {
         case BEGINNING:
            beginningWorkSpreader.populateArrayWithWorkMinutes(totalWorkInMinutes, generatorParameters, dateTimeRangeWithPeriodLength, beginingArray);
            break;
         case MIDDLE:
            middleWorkSpreader.populateArrayWithWorkMinutes(totalWorkInMinutes, generatorParameters, dateTimeRangeWithPeriodLength, beginingArray);
            break;
         case END:
            endingWorkSpreader.populateArrayWithWorkMinutes(totalWorkInMinutes, generatorParameters, dateTimeRangeWithPeriodLength, beginingArray);
            break;
         case EVEN:
            evenWorkSpreader.populateArrayWithWorkMinutes(totalWorkInMinutes, generatorParameters, dateTimeRangeWithPeriodLength, beginingArray);
            break;
      }
   }

   private int calculateNumberOfRoundedShifts(double valuePerPeriod, GeneratorParameters generatorParameters) {

      int periodLength = generatorParameters.getPlannerSettings().getPeriodLength();
      int thresholdMinutes = calculateRoundingThresholdMinutes(valuePerPeriod, generatorParameters);
      int fullPeriods = Numbers.truncate(valuePerPeriod / periodLength);
      int remainingPartialPeriodMinutes = Numbers.truncate((valuePerPeriod) % periodLength);
      return remainingPartialPeriodMinutes > 0 && remainingPartialPeriodMinutes >= thresholdMinutes ? fullPeriods + 1 : fullPeriods;
   }

   private int calculateRoundingThresholdMinutes(double valuePerPeriod,
                                                 GeneratorParameters generatorParameters) {

      double roundThreshold = valuePerPeriod < generatorParameters.getPlannerSettings().getPeriodLength() ?
                              generatorParameters.getPlannerSettings().getRoundingThresholdBelowOne() :
                              generatorParameters.getPlannerSettings().getRoundingThresholdAboveOne();
      return Numbers.round(generatorParameters.getPlannerSettings().getPeriodLength() * roundThreshold);
   }
}
