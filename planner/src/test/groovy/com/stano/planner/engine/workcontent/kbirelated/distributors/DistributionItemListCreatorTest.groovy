package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

public class DistributionItemListCreatorTest extends Specification {

   def dateTimeRange24
   def dateTimeRangeWithPeriodLength
   def distributionArray
   def distributionItemListCreator = new DistributionItemListCreator();

   def "test populating an array with with period length of 0"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 7, 24, 8, 0), LocalDateTime.of(2013, 7, 24, 16, 00))
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 0)

      when:
      distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      then:
      distributionArray.size() == 0;
   }

   def "test creating an array with various period length and date span"() {
      dateTimeRange24 = new DateTimeRange(startDateTime, endDateTime)
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 0)

      def dateTimeRange = new DateTimeRange(startDateTime, endDateTime)
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange, periodLength)

      expect:
      def array = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      and:
      array.size() == size
      array.get(start).dateTime == startDateTime
      array.get(end).dateTime == endDateTime

      where:
      size | periodLength | start | end | startDateTime                          | endDateTime
      288  | 10           | 48    | 96  | LocalDateTime.of(2013, 7, 24, 8, 0)   | LocalDateTime.of(2013, 7, 24, 16, 00)
      192  | 15           | 32    | 64  | LocalDateTime.of(2013, 7, 24, 8, 0)   | LocalDateTime.of(2013, 7, 24, 16, 00)
      96   | 30           | 16    | 32  | LocalDateTime.of(2013, 7, 24, 8, 0)   | LocalDateTime.of(2013, 7, 24, 16, 00)
      96   | 30           | 16    | 32  | LocalDateTime.of(2013, 12, 31, 8, 0)  | LocalDateTime.of(2013, 12, 31, 16, 00)

      288  | 10           | 138   | 186 | LocalDateTime.of(2013, 7, 24, 23, 0)  | LocalDateTime.of(2013, 7, 25, 7, 00)
      192  | 15           | 92    | 124 | LocalDateTime.of(2013, 7, 24, 23, 0)  | LocalDateTime.of(2013, 7, 25, 7, 00)
      96   | 30           | 46    | 62  | LocalDateTime.of(2013, 7, 24, 23, 0)  | LocalDateTime.of(2013, 7, 25, 7, 00)
      96   | 30           | 46    | 62  | LocalDateTime.of(2013, 12, 31, 23, 0) | LocalDateTime.of(2014, 1, 1, 7, 00)

   }

   def "test array creation with generator parameters"() {
      def standardSet = Mock(StandardSet)
      def plannerModel = Mock(PlannerModel)
      plannerModel.getStandardSet() >> standardSet
      def assignment = Mock(Assignment)
      def plannerSettings = Mock(PlannerSettings)
      def shiftDate = LocalDate.of()

      def assignmentShiftDetail = Mock(AssignmentShiftDetail)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)
      generatorParameters.getShiftDate() >> startDateTime
      generatorParameters.getPlannerSettings().getPeriodLength() >> periodLength

      when:
      distributionArray = distributionItemListCreator.createArray(generatorParameters)

      then:
      distributionArray.size() == size

      where:
      size | periodLength | start | end | startDateTime                          | endDateTime
      288  | 10           | 48    | 96  | LocalDateTime.of(2013, 7, 24, 8, 0)   | LocalDateTime.of(2013, 7, 24, 16, 00)
      192  | 15           | 32    | 64  | LocalDateTime.of(2013, 7, 24, 8, 0)   | LocalDateTime.of(2013, 7, 24, 16, 00)
      96   | 30           | 16    | 32  | LocalDateTime.of(2013, 7, 24, 8, 0)   | LocalDateTime.of(2013, 7, 24, 16, 00)
      96   | 30           | 16    | 32  | LocalDateTime.of(2013, 12, 31, 8, 0)  | LocalDateTime.of(2013, 12, 31, 16, 00)

      288  | 10           | 138   | 186 | LocalDateTime.of(2013, 7, 24, 23, 0)  | LocalDateTime.of(2013, 7, 25, 7, 00)
      192  | 15           | 92    | 124 | LocalDateTime.of(2013, 7, 24, 23, 0)  | LocalDateTime.of(2013, 7, 25, 7, 00)
      96   | 30           | 46    | 62  | LocalDateTime.of(2013, 7, 24, 23, 0)  | LocalDateTime.of(2013, 7, 25, 7, 00)
      96   | 30           | 46    | 62  | LocalDateTime.of(2013, 12, 31, 23, 0) | LocalDateTime.of(2014, 1, 1, 7, 00)

   }

   def "test Clone"() {

      def dateTime = LocalDateTime.of(2013, 10, 18, 12, 12)
      def originalList = [new DistributionItem(50, dateTime, 10)]

      when:
      def clonedList = distributionItemListCreator.cloneAndResetArray(originalList)

      then:
      clonedList.size() == 1
      clonedList[0].period == 50
      clonedList[0].valuePerPeriod == 0.0
      clonedList[0].dateTime == dateTime
      originalList[0].period == 50
      originalList[0].valuePerPeriod == 10.0
      originalList[0].dateTime == dateTime


   }

   def "test convert"() {

      def distItem1 = new DistributionItem(7, LocalDateTime.of(2013, 1, 1, 8, 0), 123.456)
      def distItem2 = new DistributionItem(8, LocalDateTime.of(2013, 1, 1, 8, 30), 234.567)

      def distributionItemListCreator = new DistributionItemListCreator()

      when:
      def results = distributionItemListCreator.convert([distItem1, distItem2])

      then:
      results.size() == 2
      results[0].time == LocalTime.of(8, 0)
      results[0].value == 123.456
      results[1].time == LocalTime.of(8, 30)
      results[1].value == 234.567
   }
}
