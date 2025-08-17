package com.stano.planner.engine.workcontent.utlities

import java.time.LocalDateTime
import spock.lang.Specification

public class WorkContentBeanTest extends Specification {

   def "test bean "() {
      def workContentBean = new WorkContentBean()
      def shift = Mock(AssignmentShift)
      def earliestStartDateTime = LocalDateTime.of()
      def latestStartDateTime = LocalDateTime.of()
      def latestEndDateTime = LocalDateTime.of()
      def calculatedStartDateTime = LocalDateTime.of()
      def calculatedEndDateTime = LocalDateTime.of()
      def calculatedHours = 0.0;


      workContentBean.setShift(shift)
      workContentBean.setEarliestStartDateTime(earliestStartDateTime)
      workContentBean.setLatestStartDateTime(latestStartDateTime)
      workContentBean.setLatestEndDateTime(latestEndDateTime)
      workContentBean.setCalculatedStartDateTime(calculatedStartDateTime)
      workContentBean.setCalculatedEndDateTime(calculatedEndDateTime)
      workContentBean.setCalculatedHours(calculatedHours)

      expect:
      workContentBean.getShift() == shift
      workContentBean.getEarliestStartDateTime() == earliestStartDateTime
      workContentBean.getLatestStartDateTime() == latestStartDateTime
      workContentBean.getLatestEndDateTime() == latestEndDateTime
      workContentBean.getCalculatedStartDateTime() == calculatedStartDateTime
      workContentBean.getCalculatedEndDateTime() == calculatedEndDateTime
      workContentBean.getCalculatedHours() == calculatedHours

   }
}
