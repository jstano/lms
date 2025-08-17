package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.main.PlannerModel
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

public class GeneratorParametersTest extends Specification {

   def "test getters"() {

      def shiftDate = LocalDate.of(2013, 10, 17)
      def startDateTime = shiftDate.toLocalDateTime(LocalTime.of(7, 30))
      def endDateTime = shiftDate.toLocalDateTime(LocalTime.of(14, 30))
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, 30)
      def dateTimeRange = dateTimeRangeWithPeriodLength.dateTimeRange

      def standardSet = Mock(StandardSet)
      def assignment = Mock(Assignment)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getStandardSet() >> standardSet

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> 30
      plannerSettings.getMaxShift() >> 8.0

      def assignmentShift = Mock(AssignmentShift)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)
      assignmentShiftDetail.getAssignmentShift() >> assignmentShift
      assignmentShiftDetail.toDateTimeRange(shiftDate) >> dateTimeRange

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)

      expect:
      generatorParameters.getAssignment() == assignment
      generatorParameters.getAssignmentShift() == assignmentShift
      generatorParameters.getPlannerSettings() == plannerSettings
      generatorParameters.getPlannerModel() == plannerModel
      generatorParameters.getShiftDate() == shiftDate
      generatorParameters.getStandardSet() == standardSet
      generatorParameters.getShiftDateRange() == dateTimeRangeWithPeriodLength
      generatorParameters.getMaxShiftLengthInPeriods() == 16
   }
}
