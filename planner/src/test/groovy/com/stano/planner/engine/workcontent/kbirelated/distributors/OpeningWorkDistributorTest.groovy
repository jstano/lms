package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Shared
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

public class OpeningWorkDistributorTest extends Specification {

   @Shared DistributionItemListCreator distributionItemListCreator = new DistributionItemListCreator()

   void "invalid earliestStartTime should return an empty array"() {

      def periodLengthInMinutes = 30
      def workInMinutes = 60

      def earliestWorkStartTime = LocalTime.of(9, 0)
      def latestWorkEndTime = LocalTime.of(12, 0)

      def shiftDate = LocalDate.of(2014, 1, 1)
      def shiftStartDateTime = shiftDate.toLocalDateTime(LocalTime.of(8, 0))
      def shiftEndDateTime = shiftDate.toLocalDateTime(LocalTime.of(16, 0))
      def shiftDateTimeRange = DateTimeRangeWithPeriodLength.of(shiftStartDateTime, shiftEndDateTime, periodLengthInMinutes)

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> periodLengthInMinutes
      plannerSettings.getLimitShiftToMaxShift() >> false

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getShiftDateRange() >> shiftDateTimeRange
      generatorParameters.getPlannerSettings() >> plannerSettings

      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getEarliestWorkStartTime() >> earliestWorkStartTime
      shiftRelatedStandard.getLatestWorkEndTime() >> latestWorkEndTime

      def openingWorkDistributor = new OpeningWorkDistributor()
      openingWorkDistributor.distributionItemListCreator = distributionItemListCreator

      when:
      def results = openingWorkDistributor.distribute(workInMinutes, shiftRelatedStandard, generatorParameters)

      then:
      results.sum { it.valuePerPeriod } == 0
   }

   void "opening work of 1 hour from 7-8 should generate a shift from 7-8"() {

      def periodLengthInMinutes = 30
      def workInMinutes = 60

      def earliestWorkStartTime = LocalTime.of(7, 0)
      def latestWorkEndTime = LocalTime.of(8, 0)

      def shiftDate = LocalDate.of(2014, 1, 1)
      def shiftStartDateTime = shiftDate.toLocalDateTime(LocalTime.of(8, 0))
      def shiftEndDateTime = shiftDate.toLocalDateTime(LocalTime.of(16, 0))
      def shiftDateTimeRange = DateTimeRangeWithPeriodLength.of(shiftStartDateTime, shiftEndDateTime, periodLengthInMinutes)

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> periodLengthInMinutes
      plannerSettings.getLimitShiftToMaxShift() >> false

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getShiftDateRange() >> shiftDateTimeRange
      generatorParameters.getPlannerSettings() >> plannerSettings

      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getEarliestWorkStartTime() >> earliestWorkStartTime
      shiftRelatedStandard.getLatestWorkEndTime() >> latestWorkEndTime

      def openingWorkDistributor = new OpeningWorkDistributor()
      openingWorkDistributor.distributionItemListCreator = distributionItemListCreator

      when:
      def resultArray = openingWorkDistributor.distribute(workInMinutes, shiftRelatedStandard, generatorParameters)

      then:
      resultArray.sum { it.valuePerPeriod } == workInMinutes
      resultArray[14].valuePerPeriod == 30.0
      resultArray[15].valuePerPeriod == 30.0
   }

   void "opening work of 1 hour from 8-9 should generate a shift from 8-9"() {

      def periodLengthInMinutes = 30
      def workInMinutes = 60

      def earliestWorkStartTime = LocalTime.of(8, 0)
      def latestWorkEndTime = LocalTime.of(9, 0)

      def shiftDate = LocalDate.of(2014, 1, 1)
      def shiftStartDateTime = shiftDate.toLocalDateTime(LocalTime.of(8, 0))
      def shiftEndDateTime = shiftDate.toLocalDateTime(LocalTime.of(16, 0))
      def shiftDateTimeRange = DateTimeRangeWithPeriodLength.of(shiftStartDateTime, shiftEndDateTime, periodLengthInMinutes)

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> periodLengthInMinutes
      plannerSettings.getLimitShiftToMaxShift() >> false

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getShiftDateRange() >> shiftDateTimeRange
      generatorParameters.getPlannerSettings() >> plannerSettings

      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getEarliestWorkStartTime() >> earliestWorkStartTime
      shiftRelatedStandard.getLatestWorkEndTime() >> latestWorkEndTime

      def openingWorkDistributor = new OpeningWorkDistributor()
      openingWorkDistributor.distributionItemListCreator = distributionItemListCreator

      when:
      def resultArray = openingWorkDistributor.distribute(workInMinutes, shiftRelatedStandard, generatorParameters)

      then:
      resultArray.sum { it.valuePerPeriod } == workInMinutes
      resultArray[16].valuePerPeriod == 30.0
      resultArray[17].valuePerPeriod == 30.0
   }

   def "should calculate earliest / latest times if either is null"() {

      def periodLengthInMinutes = 30

      def shiftDate = LocalDate.of(2014, 1, 1)
      def shiftStartDateTime = shiftDate.toLocalDateTime(LocalTime.of(6, 0))
      def shiftEndDateTime = shiftDate.toLocalDateTime(LocalTime.of(14, 0))
      def shiftDateTimeRange = DateTimeRangeWithPeriodLength.of(shiftStartDateTime, shiftEndDateTime, periodLengthInMinutes)

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> periodLengthInMinutes
      plannerSettings.getLimitShiftToMaxShift() >> false

      def plannerModel = new PlannerModel()
      plannerModel.maxDurationMinutesForDynamicWork = 120

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getShiftDateRange() >> shiftDateTimeRange
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerModel() >> plannerModel

      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getEarliestWorkStartTime() >> earliestTime
      shiftRelatedStandard.getLatestWorkEndTime() >> latestTime

      def openingWorkDistributor = new OpeningWorkDistributor()
      openingWorkDistributor.distributionItemListCreator = distributionItemListCreator

      when:
      def resultArray = openingWorkDistributor.distribute(workMinutes, shiftRelatedStandard, generatorParameters)

      then:
      resultArray.sum { it.valuePerPeriod } == workMinutes
      resultArray[0..startPeriodExpected-1].each {
         assert it.valuePerPeriod == 0
      }
      resultArray[startPeriodExpected..endPeriodExpected].each {
         assert it.valuePerPeriod == periodValues
      }
      resultArray[endPeriodExpected+1..47].each {
         assert it.valuePerPeriod == 0
      }

      where:
      earliestTime           | latestTime             | workMinutes | startPeriodExpected | endPeriodExpected | periodValues
      null                   | null                   | 60          | 10                  | 11                | 30
      null                   | null                   | 240         | 8                   | 11                | 60
      LocalTime.of(1, 0, 0) | null                   | 240         | 4                   | 11                | 30
      null                   | LocalTime.of(7, 0, 0) | 240         | 10                  | 13                | 60
      LocalTime.of(1, 0, 0) | LocalTime.of(7, 0, 0) | 240         | 6                   | 13                | 30
   }
}
