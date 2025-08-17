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

public class MaximumValuesAdjusterTest extends Specification {

   def plannerModel = Mock(PlannerModel)
   def assignment = Mock(Assignment)
   def assignmentShiftDetail = Mock(AssignmentShiftDetail)
   def assignmentShift = Mock(AssignmentShift)
   def plannerSettings = Mock(PlannerSettings)
   def startDateTime = LocalDateTime.of(2013, 9, 26, 8, 0)
   def endDateTime = LocalDateTime.of(2013, 9, 26, 20, 0)
   def dateTimeRange = DateTimeRange.of(startDateTime, endDateTime)
   def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, startDateTime.toLocalDate(), assignmentShiftDetail)
   def arrayHelper = new ArrayHelper()
   def startIndex = 16
   def periodLength = 30
   def maximumValuesAdjuster = new MaximumValuesAdjuster()

   def setup() {

      assignmentShiftDetail.getAssignmentShift() >> assignmentShift
      assignmentShiftDetail.toDateTimeRange(startDateTime.toLocalDate()) >> dateTimeRange
      plannerSettings.getPeriodLength() >> periodLength
      generatorParameters.getShiftDateRange() >> dateTimeRange
   }

   def "should truncate the bodies to 3, with the overflow flowing into periods after the end of the shift"() {

      plannerSettings.getTruncateMaxCoverage() >> false

      def bodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(bodiesPerPeriod(), startIndex, bodiesList)

      def maxBodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(maxBodiesFor0800To2200(3), startIndex, maxBodiesList)

      when:
      def distributionArray = maximumValuesAdjuster.applyMaximumValuesToBodies(bodiesList, maxBodiesList, generatorParameters)

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      distributionArray.subList(16, 40).collect { it.valuePerPeriod } == [2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 3, 3, 3, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3]
   }

   def "should truncate the bodies to 3, with the overflow being discarded"() {

      plannerSettings.getTruncateMaxCoverage() >> true

      def bodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(bodiesPerPeriod(), startIndex, bodiesList)

      def maxBodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(maxBodiesFor0800To2200(3), startIndex, maxBodiesList)

      when:
      def distributionArray = maximumValuesAdjuster.applyMaximumValuesToBodies(bodiesList, maxBodiesList, generatorParameters)

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      distributionArray.subList(16, 40).collect { it.valuePerPeriod } == [2, 2, 2, 2, 3, 3, 2, 2, 2, 2, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 2]
   }

   def "test zeros in the max results"() {

      plannerSettings.getTruncateMaxCoverage() >> false

      def bodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(bodiesPerPeriod(), startIndex, bodiesList)

      def maxBodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(maxBodiesFor0800To2200WithZeros(), startIndex, maxBodiesList)

      when:
      def distributionArray = maximumValuesAdjuster.applyMaximumValuesToBodies(bodiesList, maxBodiesList, generatorParameters)

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      distributionArray.subList(16, 40).collect { it.valuePerPeriod } == maxResultsWithZero()

   }

   def bodiesPerPeriod() {
      [2, 2, 2, 2, 4, 3, 2, 2, 2, 2, 5, 2, 2, 2, 2, 2, 2, 2, 2, 2, 4, 10, 4, 2, 3, 3]
   }

   def maxResultsWithZero() {
      [2, 2, 2, 2, 3, 3, 3, 2, 2, 2, 3, 4, 2, 2, 2, 2, 2, 2, 2, 2, 3, 3, 3, 3]
   }

   def maxBodiesFor0800To2200(maxBodiesPerPeriod) {
      def maxBodies = []
      24.times { maxBodies.add(maxBodiesPerPeriod) }
      return maxBodies
   }

   def maxBodiesFor0800To2200WithZeros() {
      def maxBodies = []

      (1..11).each { maxBodies.add(3) }
      (12..13).each { maxBodies.add(0) }
      (14..24).each { maxBodies.add(3) }

      return maxBodies
   }
}
