package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

import java.time.LocalDateTime

public class WorkContentTrackerBeanTest extends Specification {

   def "testing getters and setters so we have higher code coverage"() {

      def startDateTime = LocalDateTime.of(2013, 8, 26, 6, 30)
      def endDateTime = LocalDateTime.of(2013, 8, 26, 22, 30)

      def generatorParameters = Mock(GeneratorParameters)
      def plannerSettings = Mock(PlannerSettings)
      def assignmentShift = Mock(AssignmentShift)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)

      generatorParameters.getShiftDate() >> startDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> 30
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail
      generatorParameters.getPeriodsPerDay() >> 48

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()
      assignmentShiftDetail.getEndTime() >> endDateTime.toLocalTime()

      def workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)

      when:
      workContentTrackerBean.startDateTime = startDateTime
      workContentTrackerBean.endDateTime = endDateTime
      workContentTrackerBean.minValue = 100

      then:
      workContentTrackerBean.startDateTime == startDateTime
      workContentTrackerBean.endDateTime == endDateTime
      workContentTrackerBean.minValue == 100
   }

   def "test start and end index"() {

      def generatorParameters = Mock(GeneratorParameters)
      def plannerSettings = Mock(PlannerSettings)
      def assignmentShift = Mock(AssignmentShift)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)

      generatorParameters.getShiftDate() >> startDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> 30
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail
      generatorParameters.getPeriodsPerDay() >> 48

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()
      assignmentShiftDetail.getEndTime() >> endDateTime.toLocalTime()

      def workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)

      when:
      workContentTrackerBean.startDateTime = startDateTime
      workContentTrackerBean.endDateTime = endDateTime

      then:
      workContentTrackerBean.startingIndex == expectedStartIndex
      workContentTrackerBean.endingIndex == expectedEndIndex

      where:
      startDateTime                         | endDateTime                          | expectedStartIndex | expectedEndIndex
      LocalDateTime.of(2014, 1, 1, 0, 0)   | LocalDateTime.of(2014, 1, 1, 8, 0)  | 0                  | 16
      LocalDateTime.of(2014, 1, 1, 8, 0)   | LocalDateTime.of(2014, 1, 1, 16, 0) | 16                 | 32
      LocalDateTime.of(2014, 1, 1, 23, 30) | LocalDateTime.of(2014, 1, 2, 7, 30) | 47                 | 63
      LocalDateTime.of(2014, 1, 1, 22, 0)  | LocalDateTime.of(2014, 1, 2, 6, 0)  | 44                 | 60

   }
}
