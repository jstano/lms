package com.stano.planner.engine.workcontent.calculator

import com.stano.planner.engine.entities.AssignmentPlannerSettings
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedCalculationResult
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import java.time.LocalDate
import java.time.LocalTime
import spock.lang.Shared
import spock.lang.Specification

public class WorkContentCalculatorTest extends Specification {

   @Shared WorkContentCalculator workContentCalculator
   @Shared assignmentShiftDetail
   @Shared generatorParameters
   @Shared simpleNonFlowedCalculationResult
   @Shared shiftRelatedStandards
   @Shared shiftDate = LocalDate.of(2013, 12, 25)

   def setup() {
      def plannerModel = new PlannerModel()
      def job = Mock(Assignment)
      def startTime = LocalTime.of(7, 0, 0)
      def endTime = LocalTime.of(17, 0, 0)

      assignmentShiftDetail = new AssignmentShiftDetail()
      assignmentShiftDetail.startTime = startTime
      assignmentShiftDetail.endTime = endTime

      def shiftRelatedStandard = Mock(ShiftRelatedStandard)

      shiftRelatedStandards = [shiftRelatedStandard]
      simpleNonFlowedCalculationResult = new SimpleNonFlowedCalculationResult()
      simpleNonFlowedCalculationResult.remainingWorkHours = 1.25
      simpleNonFlowedCalculationResult.numberOfFullTimeShifts = 22
      simpleNonFlowedCalculationResult.job = job
      simpleNonFlowedCalculationResult.shiftDate = shiftDate
      job.getShiftRelatedStandards() >> shiftRelatedStandards

      def plannerSettings = new AssignmentPlannerSettings()
      plannerSettings.maxShift = 8
      plannerSettings.periodLength = 15

      generatorParameters = new GeneratorParameters(plannerModel, job, plannerSettings, shiftDate, assignmentShiftDetail)

      workContentCalculator = new WorkContentCalculator(simpleNonFlowedCalculationResult,
                                                        generatorParameters)
   }

   def "calculates the correct start and end time for a full shift starting at beginning of shift"() {
      assignmentShiftDetail.startTime = shiftStart
      assignmentShiftDetail.endTime = shiftEnd

      expect:
      resultingRange == workContentCalculator.calculateFullShiftWorkDateTimeRangeForStartOfShift()

      where:
      shiftStart | shiftEnd  | resultingRange                                               | scenario
      lt(7, 0)   | lt(15, 0) | dtr(ldt(shiftDate, 7, 0), ldt(shiftDate, 15, 0))             | "Shift length 8 : Max Shift 8"
      lt(20, 0)  | lt(2, 0)  | dtr(ldt(shiftDate, 20, 0), ldt(shiftDate.plusDays(1), 2, 0)) | "Shift length 8 : Max Shift 8 : Shift End time before start time so ends the following day."
      lt(6, 0)   | lt(16, 0) | dtr(ldt(shiftDate, 6, 0), ldt(shiftDate, 14, 0))             | "Shift length 10 : Max Shift 8 : Result ends two hours before the shift end time."
   }

   def "calculates the correct start and end time for a full shift ending at end of shift"() {
      assignmentShiftDetail.startTime = shiftStart
      assignmentShiftDetail.endTime = shiftEnd

      expect:
      resultingRange == workContentCalculator.calculateFullShiftWorkDateTimeRangeForEndOfShift()

      where:
      shiftStart | shiftEnd  | resultingRange                                               | scenario
      lt(7, 0)   | lt(15, 0) | dtr(ldt(shiftDate, 7, 0), ldt(shiftDate, 15, 0))             | "Shift length 8 : Max Shift 8"
      lt(20, 0)  | lt(2, 0)  | dtr(ldt(shiftDate, 20, 0), ldt(shiftDate.plusDays(1), 2, 0)) | "Shift length 8 : Max Shift 8 : Endtime efore start time so ends the following day."
      lt(6, 0)   | lt(16, 0) | dtr(ldt(shiftDate, 8, 0), ldt(shiftDate, 16, 0))             | "Shift length 10 : Max Shift 8 : Result starts two hours after the shift start time."
   }

   def "calculates the correct start and endtime for a partial shift: starts at begining of shift"() {

      expect:
      dtr(ldt(shiftDate, 7, 0), ldt(shiftDate, 8, 15)) == workContentCalculator.calculateRemainingWorkDateTimeRange()
   }

   def "test getNumberOfFullShifts"() {
      when:
      def expectedResult = workContentCalculator.getNumberOfFullShifts()

      then:
      22 == expectedResult
   }

   def "test getRemainingWorkHours"() {
      when:
      def expectedResult = workContentCalculator.getRemainingWorkHours()

      then:
      1.25d == expectedResult
   }
}
