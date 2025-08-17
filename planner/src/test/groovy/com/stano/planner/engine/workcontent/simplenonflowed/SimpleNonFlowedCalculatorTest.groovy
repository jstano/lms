package com.stano.planner.engine.workcontent.simplenonflowed

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.MealBreak
import com.stano.planner.engine.entities.NonMealBreak
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.PropertyPlannerSettings
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

import java.time.LocalDate

public class SimpleNonFlowedCalculatorTest extends Specification {

   def propertyPlannerSettings
   def simpleNonFlowedCalculator
   def generatorParameters
   def plannerSettings

   def setup() {
      def standardSet = Mock(StandardSet)
      def plannerModel = Mock(PlannerModel)
      plannerModel.getStandardSet() >> standardSet
      def assignment = Mock(Assignment)
      plannerSettings = Mock(PlannerSettings)
      def shiftDate = LocalDate.of()
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)

      generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)
      generatorParameters.plannerSettings >> plannerSettings

      simpleNonFlowedCalculator = new SimpleNonFlowedCalculator();
      propertyPlannerSettings = Mock(PropertyPlannerSettings);
   }

   def testCalculations() {

      generatorParameters.assignmentShiftDetail.getShiftLength() >> 8.0

      plannerSettings.getPeriodLength() >> periodLength
      plannerSettings.getMinShift() >> minShift
      plannerSettings.getMaxShift() >> maxShift
      plannerSettings.getMealBreak() >> mealBreak
      plannerSettings.getNonMealBreak() >> nonMealBreak
      plannerSettings.getRoundingThresholdBelowOne() >> roundBelowOne
      plannerSettings.getRoundingThresholdAboveOne() >> roundAboveOne

      generatorParameters.getPlannerSettings() >> plannerSettings

      when:
      def result = simpleNonFlowedCalculator.calculate(generatorParameters, (int)totalMinutes)

      then:
      result.numberOfFullTimeShifts == fullShifts
      result.remainingWorkHours == remainingWork
      result.workHoursToCoverBreaks == workToCoverBreaks

      where:
      fullShifts | remainingWork | workToCoverBreaks | totalMinutes   | minShift | maxShift | mealBreak               | nonMealBreak               | roundBelowOne | roundAboveOne | periodLength
      27         | 4             | 0.0               | tm("220h")     | 0        | 8        | MealBreak.withNoBreak() | NonMealBreak.withNoBreak() | 0.0           | 0.0           | 30
      29         | 2.5           | 14.5              | tm("220h")     | 0        | 8        | new MealBreak(5, 0.5)   | NonMealBreak.withNoBreak() | 0.0           | 0.0           | 30
      30         | 2.75          | 22.75             | tm("220h")     | 0        | 8        | MealBreak.withNoBreak() | new NonMealBreak(2, 0.25)  | 0.0           | 0.0           | 30
      31         | 3.25          | 31.25             | tm("220h")     | 0        | 8        | new MealBreak(5, 0.5)   | new NonMealBreak(2, 0.25)  | 0.0           | 0.0           | 30
      0          | 0.5           | 0                 | tm("0h, 2m")   | 0        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.0           | 0.2           | 30
      0          | 0             | 0                 | tm("0h, 2m")   | 0        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      1          | 0             | 0.5               | tm("7h, 32m")  | 0        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      1          | 0.5           | 0.5               | tm("7h, 36m")  | 0        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      0          | 3.0           | 0.0               | tm("2h, 46m")  | 0        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      0          | 4.5           | 0.0               | tm("4h, 33m")  | 0        | 8        | new MealBreak(5, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      1          | 4.5           | 0.5               | tm("12h, 3m")  | 0        | 8        | new MealBreak(5, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      1          | 5.5           | 1.0               | tm("12h, 16m") | 0        | 8        | new MealBreak(5, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      1          | 4.75          | 0.5               | tm("12h, 16m") | 0        | 8        | new MealBreak(5, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 15
      0          | 4.5           | 0.5               | tm("0h, 2m")   | 4        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.0           | 0.2           | 30
      0          | 0             | 0                 | tm("0h, 2m")   | 4        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      1          | 4.5           | 1.0               | tm("7h, 36m")  | 4        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
      0          | 4.5           | 0.5               | tm("2h, 46m")  | 4        | 8        | new MealBreak(4, 0.5)   | NonMealBreak.withNoBreak() | 0.1           | 0.2           | 30
   }

   def "If shift length is less than Min shift then shift length takes precedence"() {

      generatorParameters.assignmentShiftDetail.getShiftLength() >> 3.0

      plannerSettings.getPeriodLength() >> 15
      plannerSettings.getMinShift() >> 4
      plannerSettings.getMaxShift() >> 8
      plannerSettings.getMealBreak() >> MealBreak.withNoBreak()
      plannerSettings.getNonMealBreak() >> NonMealBreak.withNoBreak()
      plannerSettings.getRoundingThresholdBelowOne() >> 0.1
      plannerSettings.getRoundingThresholdAboveOne() >> 0.2

      when:
      def result = simpleNonFlowedCalculator.calculate(generatorParameters, tm('4h'))

      then:
      result.numberOfFullTimeShifts == 1
      result.remainingWorkHours == 3.0
      result.workHoursToCoverBreaks == 0.0
   }

   int tm(String timeString) {
      def splitString = timeString.split(",")
      int minutes = 0
      int hours = Integer.parseInt(splitString[0].replaceAll("[^0-9]", ""))
      if (timeString.contains(",")) {
         minutes = Integer.parseInt(splitString[1].replaceAll("[^0-9]", ""))
      }
      hours * 60 + minutes
   }
}
