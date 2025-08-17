package com.stano.planner.engine.workcontent.simplenonflowed

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.LaborLevel
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.WorkContentType
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime

public class WorkContentCreatorUtilityTest extends Specification {

   def "test to verify a record was created successfully"() {

      def jobLaborLevel = new LaborLevel(job: true)
      def job = new Assignment(level: jobLaborLevel)
      def assignment = new Assignment(parentAssignment: job)
      def shiftDate = LocalDate.of(2013, 7, 3)
      def earliestStartDateTime = LocalDateTime.of(2013, 07, 03, 7, 0)
      def latestStartDateTime = LocalDateTime.of(2013, 07, 03, 9, 0)
      def latestEndDateTime = LocalDateTime.of(2013, 07, 03, 17, 30)
      def calculatedStartDateTime = LocalDateTime.of(2013, 07, 03, 7, 30)
      def calculatedEndDateTime = LocalDateTime.of(2013, 07, 03, 17, 15)
      def calculatedHours = 220

      when:
      def workContents = WorkContentCreatorUtility.createWorkContentRecord([PlanType.FORECAST, PlanType.ORIGINAL], assignment,
                                                                           shiftDate, earliestStartDateTime, latestStartDateTime, latestEndDateTime,
                                                                           calculatedStartDateTime, calculatedEndDateTime, calculatedHours)

      then:
      workContents.size() == 2

      def forecastWorkContent = workContents.find { it.shiftType == PlanType.FORECAST }
      def originalWorkContent = workContents.find { it.shiftType == PlanType.ORIGINAL }

      forecastWorkContent.shiftType == PlanType.FORECAST
      forecastWorkContent.job == job
      forecastWorkContent.assignment == assignment
      forecastWorkContent.shiftDate == shiftDate
      forecastWorkContent.workContentType == WorkContentType.NON_EVENT_RELATED
      forecastWorkContent.earliestStartDateTime == earliestStartDateTime
      forecastWorkContent.preferredStartDateTime == latestStartDateTime
      forecastWorkContent.calculatedStartDateTime == calculatedStartDateTime
      forecastWorkContent.calculatedEndDateTime == calculatedEndDateTime
      forecastWorkContent.calculatedEndDateTime == calculatedEndDateTime
      forecastWorkContent.calculatedHours == calculatedHours
      forecastWorkContent.adjustedHours == calculatedHours

      originalWorkContent.shiftType == PlanType.ORIGINAL
      originalWorkContent.job == job
      originalWorkContent.assignment == assignment
      originalWorkContent.shiftDate == shiftDate
      originalWorkContent.workContentType == WorkContentType.NON_EVENT_RELATED
      originalWorkContent.earliestStartDateTime == earliestStartDateTime
      originalWorkContent.preferredStartDateTime == latestStartDateTime
      originalWorkContent.calculatedStartDateTime == calculatedStartDateTime
      originalWorkContent.calculatedEndDateTime == calculatedEndDateTime
      originalWorkContent.calculatedEndDateTime == calculatedEndDateTime
      originalWorkContent.calculatedHours == calculatedHours
      originalWorkContent.adjustedHours == calculatedHours
   }
}
