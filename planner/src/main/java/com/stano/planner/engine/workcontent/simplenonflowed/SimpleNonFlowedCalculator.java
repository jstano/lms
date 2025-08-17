package com.stano.planner.engine.workcontent.simplenonflowed;

import com.unifocus.framework.numbers.Numbers;
import com.stano.planner.engine.entities.MealBreak;
import com.stano.planner.engine.entities.NonMealBreak;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.workcontent.utlities.BreakLengthCalculator;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.stereotype.Component;

import static org.joda.time.DateTimeConstants.*;

@Component
public class SimpleNonFlowedCalculator {

   public SimpleNonFlowedCalculationResult calculate(GeneratorParameters generatorParameters, int totalWorkMinutes) {

      PlannerSettings plannerSettings = generatorParameters.getPlannerSettings();

      double shiftLength = getShiftLength(generatorParameters, plannerSettings);
      double productiveFullShiftHours = BreakLengthCalculator.calculateProductiveTimeFromTotalDuration(shiftLength,
                                                                                                       generatorParameters.getPlannerSettings().getMealBreak(),
                                                                                                       generatorParameters.getPlannerSettings().getNonMealBreak());
      double breakHoursPerFullShift = shiftLength - productiveFullShiftHours;

      double totalWorkHours = Numbers.roundHours((double)totalWorkMinutes / MINUTES_PER_HOUR);
      int fullTimeShifts = Numbers.truncate(totalWorkHours / productiveFullShiftHours);
      double paidBreaksForFullTimeShifts = fullTimeShifts * breakHoursPerFullShift;

      double remainingWorkHours = getRemainingWorkHours(generatorParameters, productiveFullShiftHours, totalWorkHours, fullTimeShifts);
      double paidBreaksForRemainingWork = remainingWorkHours == 0 ? 0 : calculatePaidBreaksForRemainingWork(remainingWorkHours, generatorParameters);

      return createResults(generatorParameters,
                           fullTimeShifts,
                           remainingWorkHours + paidBreaksForRemainingWork,
                           paidBreaksForFullTimeShifts + paidBreaksForRemainingWork);
   }

   private double getRemainingWorkHours(GeneratorParameters generatorParameters,
                                        double productiveFullShiftHours,
                                        double totalWorkHours,
                                        int fullTimeShifts) {

      double minShift = generatorParameters.getPlannerSettings().getMinShift();
      double remainingWorkHours = Numbers.roundHours(totalWorkHours % productiveFullShiftHours);
      if (Numbers.round(remainingWorkHours * MINUTES_PER_HOUR) < calculateRoundingThresholdMinutes(fullTimeShifts, generatorParameters)) {
         remainingWorkHours = 0;
      }
      else {
         if (remainingWorkHours < minShift) {
            double shiftLength = generatorParameters.getAssignmentShiftDetail().getShiftLength();
            remainingWorkHours = shiftLength < minShift ? shiftLength : minShift;
         }
      }

      return roundRemainingHoursToNearestPeriod(remainingWorkHours, generatorParameters);
   }

   private double getShiftLength(GeneratorParameters generatorParameters, PlannerSettings plannerSettings) {

      return plannerSettings.getMaxShift() > 0 && plannerSettings.getMaxShift() < generatorParameters.getAssignmentShiftDetail().getShiftLength() ?
             plannerSettings.getMaxShift() :
             generatorParameters.getAssignmentShiftDetail().getShiftLength();
   }

   private SimpleNonFlowedCalculationResult createResults(GeneratorParameters generatorParameters,
                                                          int fullTimeShifts,
                                                          double remainingWorkHours,
                                                          double workToCoverBreaks) {

      SimpleNonFlowedCalculationResult simpleNonFlowedCalculationResult = new SimpleNonFlowedCalculationResult();
      simpleNonFlowedCalculationResult.setNumberOfFullTimeShifts(fullTimeShifts);
      simpleNonFlowedCalculationResult.setRemainingWorkHours(remainingWorkHours);
      simpleNonFlowedCalculationResult.setJob(generatorParameters.getAssignment());
      simpleNonFlowedCalculationResult.setAssignmentShift(generatorParameters.getAssignmentShift());
      simpleNonFlowedCalculationResult.setShiftDate(generatorParameters.getShiftDate());
      simpleNonFlowedCalculationResult.setWorkHoursToCoverBreaks(workToCoverBreaks);

      return simpleNonFlowedCalculationResult;
   }

   private double calculatePaidBreaksForRemainingWork(double remainingWorkHours, GeneratorParameters generatorParameters) {

      if (remainingWorkHours == 0) {
         return 0d;
      }

      MealBreak mealBreak = generatorParameters.getPlannerSettings().getMealBreak();
      NonMealBreak nonMealBreak = generatorParameters.getPlannerSettings().getNonMealBreak();

      return BreakLengthCalculator.calculateBreakInFractionalHours(remainingWorkHours, mealBreak, nonMealBreak);
   }

   private double roundRemainingHoursToNearestPeriod(double remainingHours, GeneratorParameters generatorParameters) {

      int remainingWorkMinutes = Numbers.round(remainingHours * MINUTES_PER_HOUR);
      int periodLength = generatorParameters.getPlannerSettings().getPeriodLength();
      if (remainingWorkMinutes > 0 && remainingWorkMinutes < periodLength) {
         return Numbers.roundHours((double)periodLength/MINUTES_PER_HOUR);
      }

      int fullPeriods = Numbers.round((double)remainingWorkMinutes / periodLength);
      return Numbers.roundHours((double)fullPeriods * periodLength / MINUTES_PER_HOUR);
   }

   private int calculateRoundingThresholdMinutes(int fullTimeShifts,
                                                  GeneratorParameters generatorParameters) {

      double roundThreshold = fullTimeShifts < 1 ? generatorParameters.getPlannerSettings().getRoundingThresholdBelowOne() :
                              generatorParameters.getPlannerSettings().getRoundingThresholdAboveOne();
      return Numbers.truncate(generatorParameters.getPlannerSettings().getPeriodLength() * roundThreshold);
   }
}
