package com.stano.planner.engine.workcontent.calculator;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.TaskStandardDetail;
import com.stano.planner.engine.entities.TaskStandardFrequency;
import com.stano.planner.engine.entities.TaskStandardRange;
import com.stano.planner.engine.entities.Units;
import com.stano.planner.engine.entities.WorkContentLogDetail;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.stereotype.Component;

@Component
public class CalculateWorkMinutesPerUnit {

   public double calculate(Units units, Double standardValue, int kbiValue, double shiftLength, WorkContentLogDetail workContentLogDetail) {

      if (standardValue == 0.0) {
         return 0.0;
      }

      switch (units) {
         case HOURS_PER_UNIT:
            double hoursPerUnitResult = roundMinutes(standardValue * kbiValue * DateTimeConstants.MINUTES_PER_HOUR);
            workContentLogDetail.setWorkInMinutes(hoursPerUnitResult);
            workContentLogDetail.setFormula(standardValue + " * " + kbiValue + " * " + DateTimeConstants.MINUTES_PER_HOUR);
            return hoursPerUnitResult;
         case MINUTES_PER_UNIT:
            double minutesPerUnitResult = roundMinutes(standardValue * kbiValue);
            workContentLogDetail.setWorkInMinutes(minutesPerUnitResult);
            workContentLogDetail.setFormula(standardValue + " * " + kbiValue);
            return minutesPerUnitResult;
         case UNITS_PER_HOUR:
            double unitsPerHourResult = roundMinutes(kbiValue / standardValue * DateTimeConstants.MINUTES_PER_HOUR);
            workContentLogDetail.setWorkInMinutes(unitsPerHourResult);
            workContentLogDetail.setFormula(kbiValue + " / " + standardValue + " * " + DateTimeConstants.MINUTES_PER_HOUR);
            return unitsPerHourResult;
         case UNITS_PER_MINUTE:
            double unitsPerMinutesResult = roundMinutes(kbiValue / standardValue);
            workContentLogDetail.setWorkInMinutes(unitsPerMinutesResult);
            workContentLogDetail.setFormula(kbiValue + " / " + standardValue);
            return unitsPerMinutesResult;
         case HOURS:
            double hoursResult = roundMinutes(standardValue * DateTimeConstants.MINUTES_PER_HOUR);
            workContentLogDetail.setWorkInMinutes(hoursResult);
            workContentLogDetail.setFormula(standardValue + " * " + DateTimeConstants.MINUTES_PER_HOUR);
            return hoursResult;
         case MINUTES:
            double minutesResult = roundMinutes(standardValue);
            workContentLogDetail.setWorkInMinutes(minutesResult);
            workContentLogDetail.setFormula(standardValue.toString());
            return minutesResult;
         case UNITS_PER_SHIFT:
            double unitsPerShiftResult = roundMinutes(kbiValue / standardValue * shiftLength * DateTimeConstants.MINUTES_PER_HOUR);
            workContentLogDetail.setWorkInMinutes(unitsPerShiftResult);
            workContentLogDetail.setFormula(kbiValue + " / " + standardValue + " * " + shiftLength + " * " + DateTimeConstants.MINUTES_PER_HOUR);
            return unitsPerShiftResult;

         default:
            throw new IllegalArgumentException("Specified Units are not defined");
      }
   }

   public double calculateFrequencyMinutes(TaskStandardDetail taskStandardDetail,
                                           WorkContentLogDetail workContentLogDetail,
                                           int kbiValue,
                                           Environment environment) {

      double reasonableExpectancyForItems = taskStandardDetail.getReasonableExpectancy() * taskStandardDetail.getNumberOfItems();

      for (TaskStandardRange taskStandardRange : taskStandardDetail.getTaskStandardRanges()) {
         if (taskStandardRange.containsValue(kbiValue)) {
            for (TaskStandardFrequency taskStandardFrequency : taskStandardRange.getTaskStandardFrequencies()) {
               if (taskStandardFrequency.getEnvironment().getId() == environment.getId()) {
                  double totalMinutes = reasonableExpectancyForItems * taskStandardFrequency.getFrequency();
                  workContentLogDetail.setWorkInMinutes(roundMinutes(totalMinutes));
                  workContentLogDetail.setFormula(String.format("%.2f * %d", reasonableExpectancyForItems, taskStandardFrequency.getFrequency()));
                  return roundMinutes(totalMinutes);

               }
            }
         }
      }
      return 0.0;
   }

   private double roundMinutes(double value) {

      return Numbers.roundRawHours(value);
   }
}
