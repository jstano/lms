package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.ArrayHelper
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import spock.lang.Ignore
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime

public class WorkContentRecordCreatorTest extends Specification {

   def arrayHelper = new ArrayHelper()
   def workContentRecordCreator = new WorkContentRecordCreator()
   def generatorParameters
   def plannerSettings
   def assignmentShiftDetail

   def setup() {
      def assignment = Mock(Assignment)
      def standardSet = Mock(StandardSet)
      def plannerModel = Mock(PlannerModel)
      plannerModel.getPlanTypes() >> [PlanType.FORECAST, PlanType.ORIGINAL]
      plannerModel.getStandardSet() >> standardSet
      plannerSettings = Mock(PlannerSettings)
      def periodLength = 30
      plannerSettings.getPeriodLength() >> periodLength

      assignmentShiftDetail = Mock(AssignmentShiftDetail)

      generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)
   }

   def "test the number of records created"() {

      def dateTimeRange = DateTimeRange.of(startDateTime, endDateTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(array, 15, bodyCountList)

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()

      when:
      def workContentList = workContentRecordCreator.create(bodyCountList, generatorParameters)

      then:
      workContentList.size() == recordCount

      where:
      recordCount | array              | startDateTime                         | endDateTime
      2           | getAllOnesArray()  | LocalDateTime.of(2013, 8, 26, 7, 30) | LocalDateTime.of(2013, 8, 26, 12, 0)
      10          | getExample1Array() | LocalDateTime.of(2013, 8, 26, 7, 30) | LocalDateTime.of(2013, 8, 26, 12, 0)
      10          | getExample2Array() | LocalDateTime.of(2013, 8, 26, 7, 30) | LocalDateTime.of(2013, 8, 26, 12, 0)
      8           | getExample4Array() | LocalDateTime.of(2013, 8, 26, 0, 00) | LocalDateTime.of(2013, 8, 26, 23, 59)
   }

   @Ignore
   def "test the fractional hours in a record"() {
      def dateTimeRange = DateTimeRange.of(LocalDateTime.of(2013, 8, 26, 7, 30), LocalDateTime.of(2013, 8, 26, 12, 0))
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(array, startIndex, bodyCountList)

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()

      when:
      def workContentList = workContentRecordCreator.create(bodyCountList, generatorParameters)

      then:
      workContentList.size() == 2

      def forecastWorkContent = workContentList.find { it.shiftType == PlanType.FORECAST }
      forecastWorkContent.earliestStartDateTime == startDateTime
      forecastWorkContent.latestEndDateTime == endDateTime
      forecastWorkContent.calculatedHours == fractionalHours

      def originalWorkContent = workContentList.find { it.shiftType == PlanType.ORIGINAL }
      originalWorkContent.earliestStartDateTime == startDateTime
      originalWorkContent.latestEndDateTime == endDateTime
      originalWorkContent.calculatedHours == fractionalHours

      where:
      array              | index | startIndex | fractionalHours | startDateTime                          | endDateTime
      getAllOnesArray()  | 0     | 15         | 4.5             | LocalDateTime.of(2013, 8, 26, 7, 30)  | LocalDateTime.of(2013, 8, 26, 12, 0)
      getExample1Array() | 0     | 15         | 4.5             | LocalDateTime.of(2013, 8, 26, 7, 30)  | LocalDateTime.of(2013, 8, 26, 12, 0)
      getExample1Array() | 1     | 15         | 0.5             | LocalDateTime.of(2013, 8, 26, 8, 0)   | LocalDateTime.of(2013, 8, 26, 8, 30)
      getExample1Array() | 2     | 15         | 2.5             | LocalDateTime.of(2013, 8, 26, 9, 0)   | LocalDateTime.of(2013, 8, 26, 11, 30)
      getExample1Array() | 3     | 15         | 2.0             | LocalDateTime.of(2013, 8, 26, 9, 0)   | LocalDateTime.of(2013, 8, 26, 11, 0)
      getExample1Array() | 4     | 15         | 1.0             | LocalDateTime.of(2013, 8, 26, 9, 30)  | LocalDateTime.of(2013, 8, 26, 10, 30)
      getExample2Array() | 0     | 15         | 4.0             | LocalDateTime.of(2013, 8, 26, 8, 0)   | LocalDateTime.of(2013, 8, 26, 12, 0)
      getExample2Array() | 1     | 15         | 0.5             | LocalDateTime.of(2013, 8, 26, 8, 0)   | LocalDateTime.of(2013, 8, 26, 8, 30)
      getExample2Array() | 2     | 15         | 2.5             | LocalDateTime.of(2013, 8, 26, 9, 0)   | LocalDateTime.of(2013, 8, 26, 11, 30)
      getExample2Array() | 3     | 15         | 2.0             | LocalDateTime.of(2013, 8, 26, 9, 0)   | LocalDateTime.of(2013, 8, 26, 11, 0)
      getExample2Array() | 4     | 15         | 1.0             | LocalDateTime.of(2013, 8, 26, 9, 30)  | LocalDateTime.of(2013, 8, 26, 10, 30)
      getExample4Array() | 0     | 0          | 24.0            | LocalDateTime.of(2013, 8, 26, 0, 00)  | LocalDateTime.of(2013, 8, 27, 0, 00)
      getExample4Array() | 1     | 0          | 17.0            | LocalDateTime.of(2013, 8, 26, 3, 00)  | LocalDateTime.of(2013, 8, 26, 20, 0)
      getExample4Array() | 2     | 0          | 7.5             | LocalDateTime.of(2013, 8, 26, 10, 30) | LocalDateTime.of(2013, 8, 26, 18, 0)
      getExample4Array() | 3     | 0          | 2.5             | LocalDateTime.of(2013, 8, 26, 15, 30) | LocalDateTime.of(2013, 8, 26, 18, 0)
   }

   def getExample4Array() {
      return [1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 4, 4, 4, 4, 4, 2, 2, 2, 2, 1, 1, 1, 1, 1,
              1, 1, 1]
   }

   def getExample2Array() {
      return [0, 2, 1, 3, 4, 4, 3, 2, 1]
   }

   def getExample1Array() {
      return [1, 2, 1, 3, 4, 4, 3, 2, 1]
   }

   def getAllOnesArray() {
      return [1, 1, 1, 1, 1, 1, 1, 1, 1]
   }
}
