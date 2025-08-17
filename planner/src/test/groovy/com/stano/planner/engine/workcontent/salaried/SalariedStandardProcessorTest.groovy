package com.stano.planner.engine.workcontent.salaried

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.SalariedStandard
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter
import com.unifocus.framework.daterange.ArbitraryDateRange
import spock.lang.Specification

import java.time.LocalDate

public class SalariedStandardProcessorTest extends Specification {

   void testProcessStandards() {

      def date1 = LocalDate.of(2013, 1, 1)
      def date2 = LocalDate.of(2013, 1, 2)
      def dateRange = ArbitraryDateRange.of(date1, date2)

      def standardSet = Mock(StandardSet)

      def shift1 = Mock(AssignmentShift)
      def shift2 = Mock(AssignmentShift)
      def shift3 = Mock(AssignmentShift)
      def shift4 = Mock(AssignmentShift)

      def salariedStandard1 = Mock(SalariedStandard)
      def salariedStandard2 = Mock(SalariedStandard)
      def salariedStandard3 = Mock(SalariedStandard)

      def job = Mock(Assignment)
      job.getShiftsForStandardSet(standardSet) >> [shift1, shift2, shift3, shift4]
      job.getSalariedStandardsForStandardSetAndShift(standardSet, shift1) >> salariedStandard1
      job.getSalariedStandardsForStandardSetAndShift(standardSet, shift2) >> salariedStandard2
      job.getSalariedStandardsForStandardSetAndShift(standardSet, shift3) >> salariedStandard3
      job.getSalariedStandardsForStandardSetAndShift(standardSet, shift4) >> null

      def plannerModel = Mock(PlannerModel)
      plannerModel.getDates() >> dateRange
      plannerModel.getStandardSet() >> standardSet

      def plannerSettings = Mock(PlannerSettings)

      def effectiveDateFilter = Mock(EffectiveDateFilter)
      def assignmentShiftDetailService = Mock(AssignmentShiftDetailService)
      def salaryCalculator = Mock(SalaryCalculator)

      effectiveDateFilter.getEffectiveDates(plannerSettings, dateRange) >> [date1, date2]

      salaryCalculator.calculate(salariedStandard1, date1) >> 101.0
      salaryCalculator.calculate(salariedStandard2, date1) >> 102.0
      salaryCalculator.calculate(salariedStandard3, date1) >> 103.0
      salaryCalculator.calculate(salariedStandard1, date2) >> 201.0
      salaryCalculator.calculate(salariedStandard2, date2) >> 202.0
      salaryCalculator.calculate(salariedStandard3, date2) >> 203.0

      def salariedStandardProcessor = new SalariedStandardProcessor()
      salariedStandardProcessor.effectiveDateFilter = effectiveDateFilter
      salariedStandardProcessor.assignmentShiftDetailService = assignmentShiftDetailService
      salariedStandardProcessor.salaryCalculator = salaryCalculator

      def shiftDetail = Mock(AssignmentShiftDetail)
      shiftDetail.hasTimes() >> true

      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift1) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift2) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift3) >> null
      assignmentShiftDetailService.getAssignmentShiftDetail(date1, null, plannerModel, shift4) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift1) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift2) >> shiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift3) >> null
      assignmentShiftDetailService.getAssignmentShiftDetail(date2, null, plannerModel, shift4) >> shiftDetail

      when:
      def results = salariedStandardProcessor.processStandards(job, plannerModel, plannerSettings)

      then:
      results.size() == 2

      results[0].job == job
      results[0].date == date1
      results[0].forecastHours == 203.0
      results[0].standardHours == null

      results[1].job == job
      results[1].date == date2
      results[1].forecastHours == 403.0
      results[1].standardHours == null
   }

   void testProcessStandardsNoDates() {

      def date1 = LocalDate.of(2013, 1, 1)
      def date2 = LocalDate.of(2013, 1, 2)
      def dateRange = ArbitraryDateRange.of(date1, date2)

      def job = Mock(Assignment)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getDates() >> dateRange

      def plannerSettings = Mock(PlannerSettings)

      def effectiveDateFilter = Mock(EffectiveDateFilter)
      effectiveDateFilter.getEffectiveDates(plannerSettings, dateRange) >> []

      def salariedStandardProcessor = new SalariedStandardProcessor()
      salariedStandardProcessor.effectiveDateFilter = effectiveDateFilter

      when:
      def results = salariedStandardProcessor.processStandards(job, plannerModel, plannerSettings)

      then:
      results.isEmpty()
   }
}
