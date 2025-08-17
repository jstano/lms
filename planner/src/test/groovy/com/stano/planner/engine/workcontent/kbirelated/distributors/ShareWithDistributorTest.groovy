package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentPlannerSettings
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.LaborLevel
import com.stano.planner.engine.entities.ShareWithSchedule
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.loader.sharewith.ShareWithScheduleStructure
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import spock.lang.Ignore
import spock.lang.Shared
import spock.lang.Specification

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

public class ShareWithDistributorTest extends Specification {

   @Shared shareWithDistributor = new ShareWithDistributor()
   @Shared distributorTestValidation = new DistributorTestValidation()
   @Shared dateTimeRange24 = DateTimeRange.of(LocalDateTime.of(2013, 7, 24, 8, 0), LocalDateTime.of(2013, 7, 24, 16, 00))
   @Shared assignmentShiftDetail = new AssignmentShiftDetail(
      startTime: dateTimeRange24.getStartDateTime().toLocalTime(),
      endTime: dateTimeRange24.getEndDateTime().toLocalTime())

   @Shared shiftRelatedStandard = Mock(ShiftRelatedStandard)
   @Shared shareWithScheduleStructure = new ShareWithScheduleStructure()
   @Shared plannerModel = new PlannerModel(shareWithScheduleStructure: shareWithScheduleStructure)
   @Shared job = new Assignment(level: new LaborLevel(job: true))
   @Shared assignment = new Assignment(parentAssignment: job)
   @Shared plannerSettings = new AssignmentPlannerSettings(periodLength: 30)
   @Shared generatorParameters = new GeneratorParameters(
      plannerModel,
      assignment,
      plannerSettings,
      dateTimeRange24.getStartDateTime().toLocalDate(),
      assignmentShiftDetail)


   def setup() {
      shareWithDistributor.distributionItemListCreator = new DistributionItemListCreator()
   }

   def "Work in Minutes of zero should generate an empty array"() {

      when:
      def results = shareWithDistributor.distribute(minutes, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == totalMinutes

      where:
      minutes | totalMinutes
      0       | 0
   }

   def "Work in Minutes of 480 with no ShareWithSchedules should generate an array with all zeros in proper time slots"() {

      shareWithScheduleStructure.get(job, assignment, generatorParameters.getShiftDateRange()) >> []


      when:
      def results = shareWithDistributor.distribute(480, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == 0
   }


   def "Work in Minutes of 480 with a full ShareWithSchedule of the same timerange should generate an array with negative 480 minutes in proper time slots"() {

      def shareWithSchedule = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: dateTimeRange24.getStartDateTime().toLocalTime(),
         endTime: dateTimeRange24.getEndDateTime().toLocalTime(),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule)


      when:
      def results = shareWithDistributor.distribute(480, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == -480
      results[16..31].every { it.valuePerPeriod == -30 }
   }

   def "Work in Minutes of 960 with a full ShareWithSchedule of the same timerange should generate an array with negative 960 minutes in proper time slots"() {

      def shareWithSchedule = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: dateTimeRange24.getStartDateTime().toLocalTime(),
         endTime: dateTimeRange24.getEndDateTime().toLocalTime(),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule)


      when:
      def results = shareWithDistributor.distribute(960, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == -960
      results[16..31].every { it.valuePerPeriod == -60 }
   }

   def "Work in Minutes of 960 with two full ShareWithSchedules of the same timerange should generate an array with negative 960 minutes in proper time slots"() {

      def shareWithSchedule = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: dateTimeRange24.getStartDateTime().toLocalTime(),
         endTime: dateTimeRange24.getEndDateTime().toLocalTime(),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule)

      def shareWithSchedule1 = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: dateTimeRange24.getStartDateTime().toLocalTime(),
         endTime: dateTimeRange24.getEndDateTime().toLocalTime(),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule1)



      when:
      def results = shareWithDistributor.distribute(960, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == -960
      results[16..31].every { it.valuePerPeriod == -60 }
   }


   def "Work in Minutes of 480 with one half ShareWithSchedules from 8 am to 12 pm and should generate an array with negative 480 minutes and negative 30 from 8 am to 12 pm"() {

      def shareWithSchedule = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: LocalTime.of(8, 0),
         endTime: LocalTime.of(12, 0),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule)


      when:
      def results = shareWithDistributor.distribute(480, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == -480
      results[16..23].every { it.valuePerPeriod == -30 }
   }

   def "Work in Minutes of 480 with two half ShareWithSchedules of the full timerange should generate an array with negative 480 minutes in proper time slots"() {

      def shareWithSchedule = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: LocalTime.of(8, 0),
         endTime: LocalTime.of(12, 0),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule)

      def shareWithSchedule1 = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: LocalTime.of(12, 0),
         endTime: LocalTime.of(16, 0),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule1)



      when:
      def results = shareWithDistributor.distribute(480, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == -480
      results[16..31].every { it.valuePerPeriod == -30 }
   }


   @Ignore
   // This scenario needs to be discussed with Ken
   def "Work in Minutes of 480 with two half ShareWithSchedules of the 8-12  timerange should generate an array with negative 240 minutes fro,m 8-12"() {

      def shareWithSchedule = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: LocalTime.of(8, 0),
         endTime: LocalTime.of(12, 0),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule)

      def shareWithSchedule1 = new ShareWithSchedule(
         assignment: assignment,
         job: job,
         startTime: LocalTime.of(8, 0),
         endTime: LocalTime.of(12, 0),
         dayOfWeek: DayOfWeek.
            fromLocalDate(dateTimeRange24.getStartDateTime().toLocalDate()))

      shareWithScheduleStructure.shareWithScheduleList.add(shareWithSchedule1)



      when:
      def results = shareWithDistributor.distribute(480, shiftRelatedStandard, generatorParameters)

      then:
      distributorTestValidation.totalItems(results) == -240
      results[16..23].every { it.valuePerPeriod == -30 }
   }


}
