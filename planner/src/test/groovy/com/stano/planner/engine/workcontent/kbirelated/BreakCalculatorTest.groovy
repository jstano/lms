package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.BreakSpreader
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedCalculationResult
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedCalculator
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetime.DateTimeConstants
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import com.unifocus.framework.numbers.Numbers
import spock.lang.Specification

import java.time.LocalDateTime

public class BreakCalculatorTest extends Specification {

   void testHandleBreaks() {

      def startDateTime = LocalDateTime.of(2013, 1, 1, 8, 0)
      def endDateTime = LocalDateTime.of(2013, 1, 1, 16, 0)
      def dateTimeRange = DateTimeRange.of(startDateTime, endDateTime)
      def periodLength = 30
      def maxShiftInPeriods = 16
      def workHoursToCoverBreaks = 2.63
      def workToCoverBreaksInMinutes = Numbers.round(workHoursToCoverBreaks * DateTimeConstants.MINUTES_PER_HOUR)
      def totalWork = 25
      def shiftDateRange = DateTimeRangeWithPeriodLength.of(dateTimeRange, periodLength)
      def existingWork = [new DistributionItem(0, null, 10.0), new DistributionItem(1, null, 15.0)]
      def resultsList = createResultList()

      def plannerModel = Mock(PlannerModel)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)
      assignmentShiftDetail.getShiftLength() >> 8.0

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getShiftDateRange() >> shiftDateRange
      generatorParameters.getMaxShiftLengthInPeriods() >> maxShiftInPeriods
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      def simpleNonFlowedCalculationResult = Mock(SimpleNonFlowedCalculationResult)
      simpleNonFlowedCalculationResult.getWorkHoursToCoverBreaks() >> workHoursToCoverBreaks

      def simpleNonFlowedCalculator = Mock(SimpleNonFlowedCalculator)
      simpleNonFlowedCalculator.calculate(generatorParameters, totalWork) >> simpleNonFlowedCalculationResult

      def distributionItemListCreator = Mock(DistributionItemListCreator)
      distributionItemListCreator.createArray(shiftDateRange) >> resultsList

      def breakSpreader = Mock(BreakSpreader)
      breakSpreader.populateArrayWithWorkMinutes(workToCoverBreaksInMinutes , generatorParameters, shiftDateRange, resultsList, existingWork) >> {
         resultsList.each { DistributionItem distributionItem -> distributionItem.addToPeriodValue(2.0) }
      }

      def breakCalculator = new BreakCalculator()
      breakCalculator.simpleNonFlowedCalculator = simpleNonFlowedCalculator
      breakCalculator.distributionItemListCreator = distributionItemListCreator
      breakCalculator.breakSpreader = breakSpreader

      when:
      def results = breakCalculator.handleBreaks(generatorParameters, existingWork)

      then:
      results.size() == PlannerArraySizeConstants.THREEDAYSOF30
      results.sum { DistributionItem distributionItem -> distributionItem.valuePerPeriod } == 288.0
   }

   def createResultList() {
      def list = []
      (1..PlannerArraySizeConstants.THREEDAYSOF30).each { list.add(new DistributionItem(0, null, 0.0)) }
      return list
   }
}
