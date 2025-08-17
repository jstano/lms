package com.stano.planner.engine.workcontent.calculator;

import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedCalculationResult;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.datetimerange.DateTimeRange;
import com.unifocus.framework.numbers.Numbers;

import java.time.LocalDateTime;

public class WorkContentCalculator {

   private SimpleNonFlowedCalculationResult simpleNonFlowedCalculationResult;
   private GeneratorParameters generatorParameters;

   public WorkContentCalculator(SimpleNonFlowedCalculationResult simpleNonFlowedCalculationResult,
                                GeneratorParameters generatorParameters) {

      this.simpleNonFlowedCalculationResult = simpleNonFlowedCalculationResult;
      this.generatorParameters = generatorParameters;
   }

   public int getNumberOfFullShifts() {

      return simpleNonFlowedCalculationResult.getNumberOfFullTimeShifts();
   }

   public double getRemainingWorkHours() {

      return simpleNonFlowedCalculationResult.getRemainingWorkHours();
   }

   public DateTimeRange calculateFullShiftWorkDateTimeRangeForStartOfShift() {

      if (generatorParameters.getAssignmentShiftDetail().getShiftLength() <= generatorParameters.getPlannerSettings().getMaxShift()) {
         return generatorParameters.getShiftDateRange().getDateTimeRange();
      }
      LocalDateTime startDateTime = generatorParameters.getShiftDateRange().getDateTimeRange().getStartDateTime();
      return DateTimeRange.of(startDateTime,
                              startDateTime.plusMinutes(Numbers.round(generatorParameters.getPlannerSettings().getMaxShift() * DateTimeConstants.MINUTES_PER_HOUR)));

   }

   public DateTimeRange calculateFullShiftWorkDateTimeRangeForEndOfShift() {

      if (generatorParameters.getAssignmentShiftDetail().getShiftLength() <= generatorParameters.getPlannerSettings().getMaxShift()) {
         return generatorParameters.getShiftDateRange().getDateTimeRange();
      }
      LocalDateTime endDateTime = generatorParameters.getShiftDateRange().getDateTimeRange().getEndDateTime();
      return DateTimeRange.of(endDateTime.minusMinutes(Numbers.round(generatorParameters.getPlannerSettings().getMaxShift() * DateTimeConstants.MINUTES_PER_HOUR)),
                              endDateTime);

   }

   public DateTimeRange calculateRemainingWorkDateTimeRange() {

      LocalDateTime configuredShiftStart = generatorParameters.getShiftDateRange().getDateTimeRange().getStartDateTime();
      return DateTimeRange.of(configuredShiftStart,
                              configuredShiftStart.plusMinutes(Numbers.round(simpleNonFlowedCalculationResult.getRemainingWorkHours() * DateTimeConstants.MINUTES_PER_HOUR)));
   }
}
