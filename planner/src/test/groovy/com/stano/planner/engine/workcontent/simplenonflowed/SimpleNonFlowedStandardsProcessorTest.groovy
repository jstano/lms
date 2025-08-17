package com.stano.planner.engine.workcontent.simplenonflowed

import com.stano.planner.engine.audit.WorkContentLogger
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentEffectiveDate
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.WorkContent
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.calculator.TotalWorkMinutesForStandardsCalculator
import com.stano.planner.engine.workcontent.kbirelated.KbiRelatedResults
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.daterange.ArbitraryDateRange
import spock.lang.Specification

import java.time.LocalDate

public class SimpleNonFlowedStandardsProcessorTest extends Specification {

   void "test where no effective dates were returned, so no WorkContent records are created"() {

      def dateRange = ArbitraryDateRange.of(LocalDate.of(2013, 1, 1))

      def job = Mock(Assignment)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getDates() >> dateRange

      def plannerSettings = Mock(PlannerSettings)

      def effectiveDateFilter = Mock(EffectiveDateFilter)
      effectiveDateFilter.getEffectiveDates(plannerSettings, plannerModel.getDates()) >> []

      def simpleNonFlowedStandardsProcessor = new SimpleNonFlowedStandardsProcessor()
      simpleNonFlowedStandardsProcessor.effectiveDateFilter = effectiveDateFilter

      plannerSettings.getEffectiveDates() >> [new AssignmentEffectiveDate(startDate: LocalDate.of(2013, 1, 1), endDate: LocalDate.of(2013, 01, 8))]

      plannerModel.setDates(ArbitraryDateRange.of(LocalDate.of(2013, 2, 1), LocalDate.of(2013, 2, 8)))

      when:
      def results = simpleNonFlowedStandardsProcessor.processStandards(job, plannerModel, plannerSettings)

      then:
      results.isEmpty()
   }

   void testProcessStandards() {

      def date1 = LocalDate.of(2013, 1, 1)
      def date2 = LocalDate.of(2013, 1, 2)
      def dateRange = ArbitraryDateRange.of(date1, date2)

      def standardSet = Mock(StandardSet)

      def shift1 = Mock(AssignmentShift)
      def shift2 = Mock(AssignmentShift)
      def shift3 = Mock(AssignmentShift)
      def shift4 = Mock(AssignmentShift)

      def job = Mock(Assignment)
      job.getShiftsForStandardSet(standardSet) >> [shift1, shift2, shift3, shift4]

      def plannerModel = Mock(PlannerModel)
      plannerModel.getDates() >> dateRange
      plannerModel.getStandardSet() >> standardSet

      def plannerSettings = Mock(PlannerSettings)

      def effectiveDateFilter = Mock(EffectiveDateFilter)
      effectiveDateFilter.getEffectiveDates(plannerSettings, dateRange) >> [date1, date2]

      def assignmentShiftDetailService = Mock(AssignmentShiftDetailService)

      def shiftDetail = Mock(AssignmentShiftDetail)

      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift1) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift2) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift3) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift4) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift1) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift2) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift3) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift4) >> shiftDetail

      def totalWorkMinutesForStandardsCalculator = Mock(TotalWorkMinutesForStandardsCalculator)
      def simpleNonFlowedCalculator = Mock(SimpleNonFlowedCalculator)
      def simpleNonFlowedWorkContentCreator = Mock(SimpleNonFlowedWorkContentCreator)

      def totalWorkMinutes = 100
      totalWorkMinutesForStandardsCalculator.totalWorkMinutes(_ as GeneratorParameters) >> totalWorkMinutes

      def simpleNonFlowedCalculationResult = Mock(SimpleNonFlowedCalculationResult)

      simpleNonFlowedCalculator.calculate(_ as GeneratorParameters, totalWorkMinutes) >> simpleNonFlowedCalculationResult

      simpleNonFlowedWorkContentCreator.createWorkContentFromShifts(simpleNonFlowedCalculationResult, _ as GeneratorParameters) >> [Mock(WorkContent)]

      def simpleNonFlowedStandardsProcessor = new SimpleNonFlowedStandardsProcessor()
      simpleNonFlowedStandardsProcessor.totalWorkMinutesForStandardsCalculator = totalWorkMinutesForStandardsCalculator
      simpleNonFlowedStandardsProcessor.effectiveDateFilter = effectiveDateFilter
      simpleNonFlowedStandardsProcessor.simpleNonFlowedCalculator = simpleNonFlowedCalculator
      simpleNonFlowedStandardsProcessor.simpleNonFlowedWorkContentCreator = simpleNonFlowedWorkContentCreator
      simpleNonFlowedStandardsProcessor.assignmentShiftDetailService = assignmentShiftDetailService


      def flowedResults = Mock(KbiRelatedResults)
      plannerModel.getKbiRelatedResults() >> flowedResults

      def workContentLogger = Mock(WorkContentLogger)
      flowedResults.getWorkContentLogger() >> workContentLogger

      when:
      def results = simpleNonFlowedStandardsProcessor.processStandards(job, plannerModel, plannerSettings)

      then:
      results.size() == 8
   }
}
