package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentPlannerSettings
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.ArrayHelper
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import spock.lang.Shared
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime

public class DistributionMinutesToBodiesConverterTest extends Specification {

   @Shared distributionMinutesToBodiesConverter = new DistributionMinutesToBodiesConverter();

   def "test converting an array of workminutes to an array of body counts "() {
      def arrayHelper = new ArrayHelper()
      def dateTimeRange = new DateTimeRange(get730amStartDate(), getNoonEndDate())

      def standardSet = Mock(StandardSet)
      def assignment = Mock(Assignment)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)
      assignmentShiftDetail.toDateTimeRange(get730amStartDate().toLocalDate()) >> dateTimeRange
      def plannerModel = Mock(PlannerModel)
      plannerModel.getStandardSet() >> standardSet
      def plannerSettings = Mock(AssignmentPlannerSettings)
      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)

      generatorParameters.plannerSettings >> plannerSettings
      def distributorTestValidation = new DistributorTestValidation()

      def startIndex = 15
      def periodLength = 30
      def totalMinutesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)

      arrayHelper.populateTestArray(totalMinutes, startIndex, totalMinutesList)
      plannerSettings.getPeriodLength() >> periodLength
      generatorParameters.plannerSettings.getRoundingThresholdBelowOne() >> belowOne
      generatorParameters.plannerSettings.getRoundingThresholdAboveOne() >> aboveOne
      generatorParameters.getShiftDateRange() >> dateTimeRange

      when:
      def distributionArray = distributionMinutesToBodiesConverter.convert(generatorParameters, totalMinutesList)

      then:
      distributionArray.size() == totalMinutesList.size()
      distributionArray.get(14).dateTime == LocalDateTime.of(2013, 8, 26, 7, 0)
      distributionArray.get(14).valuePerPeriod == 0
      distributionArray.get(15).dateTime == LocalDateTime.of(2013, 8, 26, 7, 30)
      distributionArray.get(15).valuePerPeriod == body0
      distributionArray.get(16).dateTime == LocalDateTime.of(2013, 8, 26, 8, 0)
      distributionArray.get(16).valuePerPeriod == body1
      distributionArray.get(17).dateTime == LocalDateTime.of(2013, 8, 26, 8, 30)
      distributionArray.get(17).valuePerPeriod == body2
      distributionArray.get(18).dateTime == LocalDateTime.of(2013, 8, 26, 9, 0)
      distributionArray.get(18).valuePerPeriod == body3
      distributionArray.get(19).dateTime == LocalDateTime.of(2013, 8, 26, 9, 30)
      distributionArray.get(19).valuePerPeriod == body4
      distributionArray.get(20).dateTime == LocalDateTime.of(2013, 8, 26, 10, 0)
      distributionArray.get(20).valuePerPeriod == body5
      distributionArray.get(21).dateTime == LocalDateTime.of(2013, 8, 26, 10, 30)
      distributionArray.get(21).valuePerPeriod == body6
      distributionArray.get(22).dateTime == LocalDateTime.of(2013, 8, 26, 11, 00)
      distributionArray.get(22).valuePerPeriod == body7
      distributionArray.get(23).dateTime == LocalDateTime.of(2013, 8, 26, 11, 30)
      distributionArray.get(23).valuePerPeriod == body8
      distributionArray.get(24).dateTime == LocalDateTime.of(2013, 8, 26, 12, 0)
      distributionArray.get(24).valuePerPeriod == 0

      work == distributorTestValidation.totalItems(distributionArray)


      where:
      work | totalMinutes       | belowOne | aboveOne | body0 | body1 | body2 | body3 | body4 | body5 | body6 | body7 | body8
      21   | getExample1Array() | 0.1      | 0.2      | 1     | 2     | 1     | 3     | 4     | 4     | 3     | 2     | 1
      20   | getExample2Array() | 0.1      | 0.2      | 0     | 2     | 1     | 3     | 4     | 4     | 3     | 2     | 1

   }

   // the following totalMinutes arrays are defined the acceptance criteria spreadsheet of
   def getExample1Array() {
      return [4, 36, 32, 90, 120, 100, 90, 60, 30]
   }

   def getExample2Array() {
      return [0, 36, 32, 90, 120, 100, 90, 60, 30]
   }


   def "test rounding of values"() {
      def plannerModel = Mock(PlannerModel)
      def assignment = Mock(Assignment)
      def plannerSettings = Mock(AssignmentPlannerSettings)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)

      generatorParameters.plannerSettings.getRoundingThresholdBelowOne() >> belowOne
      generatorParameters.plannerSettings.getRoundingThresholdAboveOne() >> aboveOne

      expect:
      result == distributionMinutesToBodiesConverter.roundBodies(generatorParameters, value)


      where:
      value | result | belowOne | aboveOne
      0     | 0      | 0.1      | 0.2
      0.13  | 1      | 0.1      | 0.2
      0.4   | 1      | 0.1      | 0.2
      1.01  | 1      | 0.1      | 0.2
      1.02  | 1      | 0.1      | 0.2
      1.03  | 1      | 0.1      | 0.2
      1.04  | 1      | 0.1      | 0.2
      1.05  | 1      | 0.1      | 0.2
      1.0   | 1      | 0.1      | 0.2
      1.01  | 1      | 0.1      | 0.2
      1.1   | 1      | 0.1      | 0.2
      1.2   | 2      | 0.1      | 0.2
      1.3   | 2      | 0.1      | 0.2
      1.4   | 2      | 0.1      | 0.2
      1.5   | 2      | 0.1      | 0.2
      1.6   | 2      | 0.1      | 0.2
      1.7   | 2      | 0.1      | 0.2
      1.8   | 2      | 0.1      | 0.2
      1.9   | 2      | 0.1      | 0.2
      0.13  | 1      | 0.0      | 0.2
      1.2   | 2      | 0.0      | 0.2
      1.07  | 1      | 0.0      | 0.2
      3.0   | 3      | 0.0      | 0.2
      4.0   | 4      | 0.0      | 0.2
      4.01  | 4      | 0.0      | 0.2
      3.33  | 4      | 0.0      | 0.2
      0.13  | 1      | 0.1      | 0.5
      0.4   | 1      | 0.1      | 0.5
      1.01  | 1      | 0.1      | 0.5
      1.02  | 1      | 0.1      | 0.5
      1.03  | 1      | 0.1      | 0.5
      1.04  | 1      | 0.1      | 0.5
      1.05  | 1      | 0.1      | 0.5
      1.0   | 1      | 0.1      | 0.5
      1.01  | 1      | 0.1      | 0.5
      1.1   | 1      | 0.1      | 0.5
      1.2   | 1      | 0.1      | 0.5
      1.3   | 1      | 0.1      | 0.5
      1.4   | 1      | 0.1      | 0.5
      1.5   | 2      | 0.1      | 0.5
      1.6   | 2      | 0.1      | 0.5
      1.7   | 2      | 0.1      | 0.5
      1.8   | 2      | 0.1      | 0.5
      1.9   | 2      | 0.1      | 0.5
      5.01  | 6      | 0.0      | 0.01
      0     | 0      | 0.0      | 0.0
      0.9   | 1      | 0.0      | 0.0
      1.0   | 1      | 0.0      | 0.0
      1.01  | 2      | 0.0      | 0.0
      4.0   | 4      | 0.0      | 0.0
      4.01  | 5      | 0.0      | 0.0
   }

   def get730amStartDate() {
      return LocalDateTime.of(2013, 8, 26, 07, 30)
   }

   def getNoonEndDate() {
      return LocalDateTime.of(2013, 8, 26, 12, 00)
   }
}
