package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.WorkContentLogArrayType
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.ArrayHelper
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.util.TIntPair
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class MinMaxAdjusterTest extends Specification {

   def "test the calls"() {
      def plannerModel = Mock(PlannerModel)
      def assignment = Mock(Assignment)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)
      def assignmentShift = Mock(AssignmentShift)
      assignmentShiftDetail.getAssignmentShift() >> assignmentShift
      def plannerSettings = Mock(PlannerSettings)
      def startDateTime = LocalDateTime.of(2013, 9, 26, 8, 0)
      def endDateTime = LocalDateTime.of(2013, 9, 26, 20, 0)
      def dateTimeRange = DateTimeRange.of(startDateTime, endDateTime)

      plannerSettings.getTruncateMaxCoverage() >> false

      assignmentShiftDetail.toDateTimeRange(startDateTime.toLocalDate()) >> dateTimeRange

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, startDateTime.toLocalDate(), assignmentShiftDetail)
      def arrayHelper = new ArrayHelper()
      def startIndex = 16
      def periodLength = 30
      plannerSettings.getPeriodLength() >> periodLength
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(dateTimeRange, periodLength)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength
      def bodiesList = arrayHelper.createDistributionItemArray(dateTimeRange, periodLength)
      arrayHelper.populateTestArray(bodiesFor8amto10pm(), startIndex, bodiesList)

      def assignmentMinMaxCoverageFilter = Mock(AssignmentMinMaxCoverageFilter)
      assignmentMinMaxCoverageFilter.getMinMaxCoverage(generatorParameters) >> listOf8amTo730pmValues()

      def minMaxAdjuster = new MinMaxAdjuster()
      minMaxAdjuster.assignmentMinMaxCoverageFilter = assignmentMinMaxCoverageFilter
      def arrayTypes = [WorkContentLogArrayType.NS_TOTAL_NO_BREAK, WorkContentLogArrayType.NS_BREAK, WorkContentLogArrayType.NS_TOTAL_W_BREAK]

      when:
      def maxListResult = minMaxAdjuster.applyMinMaxValuesToList(bodiesList, generatorParameters, arrayTypes)

      then:
      maxListResult.size() == PlannerArraySizeConstants.TWODAYSOF30

   }


   def bodiesFor8amto10pm() {
      [2, 1, 2, 2, 4, 3, 2, 2, 1, 1, 1, 1, 2, 1, 1, 2, 1, 1, 1, 1, 2, 2, 2, 1]
   }

   def minResults() {
      [2, 2, 2, 2, 4, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 4, 4, 4, 2]
   }



   def listOf8amTo730pmValues() {
      def staffValues = []
      (1..84).each { staffValues.add(new TIntPair(0, 0)) }
      (85..168).each { staffValues.add(new TIntPair(2, 3)) }
      (169..288).each { staffValues.add(new TIntPair(0, 0)) }
      return staffValues
   }

   def minBodiesFor8amTo10pm() {
      def minBodies = []
      (1..23).each { minBodies.add(2) }
      return minBodies
   }

}
