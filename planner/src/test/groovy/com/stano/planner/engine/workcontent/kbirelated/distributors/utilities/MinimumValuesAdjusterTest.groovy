package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.ArrayHelper
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import spock.lang.Specification

import java.time.LocalDateTime

public class MinimumValuesAdjusterTest extends Specification {

   def plannerModel = Mock(PlannerModel)
   def assignment = Mock(Assignment)
   def assignmentShiftDetail = Mock(AssignmentShiftDetail)
   def assignmentShift = Mock(AssignmentShift)
   def plannerSettings = Mock(PlannerSettings)
   def startDateTime = LocalDateTime.of(2013, 9, 26, 8, 0)
   def endDateTime = LocalDateTime.of(2013, 9, 26, 20, 0)
   def dateTimeRange = new DateTimeRange(startDateTime, endDateTime)
   def generatorParameters
   def arrayHelper = new ArrayHelper()
   def startIndex = 16
   def periodLength = 30
   def bodiesList
   def minimumValuesAdjuster = new MinimumValuesAdjuster()
   def minBodiesList

   def setup() {
      assignmentShiftDetail.getAssignmentShift() >> assignmentShift
      assignmentShiftDetail.toDateTimeRange(startDateTime.toLocalDate()) >> dateTimeRange
      generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, startDateTime.toLocalDate(), assignmentShiftDetail)
      plannerSettings.getPeriodLength() >> periodLength
      generatorParameters.getShiftDateRange() >> dateTimeRange
      bodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      minBodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(minBodiesFor0800to2000(), startIndex, minBodiesList)
   }

   def "test apply Min Coverage"() {

      arrayHelper.populateTestArray(bodies, startIndex, bodiesList)

      when:
      def distributionArray = minimumValuesAdjuster.applyMinimumValuesToBodies(bodiesList, minBodiesList, generatorParameters)

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      distributionArray.subList(16, 40).count { it.valuePerPeriod < 2 } == 0

      def x = 0
      for (i in distributionArray.subList(16, 40)) {
         assert i.valuePerPeriod == expectedResult.get(x++)
      }

      where:
      bodies                  | expectedResult
      bodiesFor0800to2000()   | minResultsFor0800to2000()
      bodiesForPartialCheck() | minResultsForPartialCheck()
   }

   def "test that when the entire shift has no work, then no min is applied"() {

      arrayHelper.populateTestArray(bodiesForNoWork(), startIndex, bodiesList)

      when:
      def distributionArray = minimumValuesAdjuster.applyMinimumValuesToBodies(bodiesList, minBodiesList, generatorParameters)

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      distributionArray.count { it.valuePerPeriod == 0 } == 96
   }

   def bodiesFor0800to2000() {
      [2, 1, 2, 2, 4, 3, 2, 2, 1, 1, 1, 1, 2, 1, 1, 2, 1, 1, 1, 1, 4, 4, 4, 1]
   }

   def bodiesForPartialCheck() {
      [0, 0, 0, 0, 0, 3, 2, 2, 1, 1, 1, 1, 2, 0, 0, 0, 1, 1, 1, 1, 4, 0, 0, 0]
   }

   def bodiesForNoWork() {
      [0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]
   }
   def minResultsFor0800to2000() {
      [2, 2, 2, 2, 4, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 4, 4, 4, 2]
   }

   def minResultsForPartialCheck() {
      [2, 2, 2, 2, 2, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 4, 2, 2, 2]
   }

   def minBodiesFor0800to2000() {
      def minBodies = []
      (1..24).each { minBodies.add(2) }
      return minBodies
   }
}
