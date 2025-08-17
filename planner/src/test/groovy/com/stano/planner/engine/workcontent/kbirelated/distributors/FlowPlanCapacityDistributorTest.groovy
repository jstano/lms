package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.FlowPlan
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.RetentionCapacityUtilization
import com.stano.planner.engine.main.model.RetentionCapacityUtilizationProvider
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.FlowPatternArrayCreator
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.FlowPatternToDistributionFactory
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import com.unifocus.framework.numbers.Numbers
import spock.lang.Specification

import java.time.LocalDateTime

public class FlowPlanCapacityDistributorTest extends Specification {

   def standardSet
   def plannerModel
   def property
   def assignment
   def plannerSettings
   def assignmentShift
   def shiftRelatedStandard
   def flowPlan
   def flowPattern
   def flowPatternArrayCreator
   def flowPatternToDistributionFactory

   def dateTimeRange24
   def dateTimeRange48
   def distributorTestValidation
   def dateTimeRangeWithPeriodLength
   def distributionItemListCreator = new DistributionItemListCreator();


   def setup() {
      standardSet = Mock(StandardSet)
      plannerModel = Mock(PlannerModel)
      plannerModel.getStandardSet() >> standardSet
      shiftRelatedStandard = Mock(ShiftRelatedStandard)
      flowPlan = Mock(FlowPlan)
      shiftRelatedStandard.getFlowPlan() >> flowPlan
      property = Mock(Property)
      assignment = Mock(Assignment)
      plannerSettings = Mock(PlannerSettings)
      assignmentShift = Mock(AssignmentShift)
      flowPattern = Mock(FlowPattern)
      flowPatternArrayCreator = new FlowPatternArrayCreator()
      flowPatternToDistributionFactory = new FlowPatternToDistributionFactory()

      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 7, 24, 7, 0), LocalDateTime.of(2013, 7, 24, 11, 00))
      dateTimeRange48 = new DateTimeRange(LocalDateTime.of(2013, 7, 24, 23, 0), LocalDateTime.of(2013, 7, 25, 7, 00))
      distributorTestValidation = new DistributorTestValidation();
   }

   def "test apply capacity to list using all minutes since shift time is long enough to absorb"() {
      def kbi = new KBI(ID: 101)
      plannerModel.getKbiValue(_, _) >> kbiValue
      def retention = 0.75
      def capacity = 100
      def utilization = 0.75

      def retentionCapacityUtilizationProvider = Mock(RetentionCapacityUtilizationProvider)
      def retentionCapacityUtilization = new RetentionCapacityUtilization(retention, capacity, utilization)
      retentionCapacityUtilization.getRetention() >> retention
      retentionCapacityUtilization.getCapacity() >> capacity
      retentionCapacityUtilization.getUtilization() >> utilization

      retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(_, _, _, _) >> retentionCapacityUtilization
      def flowPlanCapacityDistributor = new FlowPlanCapacityDistributor(retentionCapacityUtilizationProvider: retentionCapacityUtilizationProvider)


      def dateTimeRange = new DateTimeRange(LocalDateTime.of(2013, 7, 24, 5, 0), shiftEndDateTime)
      def flowPattern = buildMinutesListForConvertingToMinutesWithCapacity()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange, PlannerArraySizeConstants.MINUTES_30)
      def listToConvert = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      def minutesWithCapacity = minutesPostCapacityWithExtraCapacity()

      when:
      def convertedList = flowPlanCapacityDistributor.applyCapacityToList(listToConvert, plannerModel, kbi, minutesOfWork, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF30
      convertedList.get(10).dateTime == LocalDateTime.of(2013, 7, 24, 5, 0)
      convertedList.get(10).valuePerPeriod == minutesWithCapacity[0]
      convertedList.get(11).dateTime == LocalDateTime.of(2013, 7, 24, 5, 30)
      convertedList.get(11).valuePerPeriod == minutesWithCapacity[1]
      convertedList.get(12).dateTime == LocalDateTime.of(2013, 7, 24, 6, 0)
      convertedList.get(12).valuePerPeriod == minutesWithCapacity[2]
      convertedList.get(13).dateTime == LocalDateTime.of(2013, 7, 24, 6, 30)
      convertedList.get(13).valuePerPeriod == minutesWithCapacity[3]
      convertedList.get(14).dateTime == LocalDateTime.of(2013, 7, 24, 7, 0)
      convertedList.get(14).valuePerPeriod == minutesWithCapacity[4]
      convertedList.get(15).dateTime == LocalDateTime.of(2013, 7, 24, 7, 30)
      convertedList.get(15).valuePerPeriod == minutesWithCapacity[5]
      convertedList.get(16).dateTime == LocalDateTime.of(2013, 7, 24, 8, 0)
      convertedList.get(16).valuePerPeriod == minutesWithCapacity[6]
      convertedList.get(17).dateTime == LocalDateTime.of(2013, 7, 24, 8, 30)
      convertedList.get(17).valuePerPeriod == minutesWithCapacity[7]
      convertedList.get(18).dateTime == LocalDateTime.of(2013, 7, 24, 9, 0)
      convertedList.get(18).valuePerPeriod == minutesWithCapacity[8]
      convertedList.get(19).dateTime == LocalDateTime.of(2013, 7, 24, 9, 30)
      convertedList.get(19).valuePerPeriod == minutesWithCapacity[9]
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 7, 24, 10, 0)
      convertedList.get(20).valuePerPeriod == minutesWithCapacity[10]
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 7, 24, 10, 30)
      convertedList.get(21).valuePerPeriod == valueForLastPeriod
      usedMinutes == Numbers.roundRawHours(distributorTestValidation.totalItems(convertedList))

      where:
      usedMinutes | minutesOfWork | kbiValue | valueForLastPeriod | shiftEndDateTime
      1154.99     | 1155          | 881      | 83.9136            | LocalDateTime.of(2013, 7, 24, 11, 0)
      1071.0764   | 1155          | 881      | 0                  | LocalDateTime.of(2013, 7, 24, 10, 30)

   }

   def buildMinutesListForConvertingToMinutesWithCapacity() {
      def flowPattern = new FlowPattern()
      flowPattern.setName("Testing 30 minute periods")

      def earlyList = flowPatternArrayCreator.buildEmptyFlowPatternPeriod(10)
      flowPattern.getFlowPatternPeriod().addAll(earlyList)

      def workPercentages5to11 = flowPatternArrayCreator.buildPopulatedFlowPeriods(minutesPreCapacity())
      flowPattern.getFlowPatternPeriod().addAll(workPercentages5to11)

      def lateList = flowPatternArrayCreator.buildEmptyFlowPatternPeriod(27)
      flowPattern.getFlowPatternPeriod().addAll(lateList)
      return flowPattern

   }

   def minutesPreCapacity() {
      return [91.82, 94.36, 98.29, 111.46, 104.87, 124.51, 111.46, 115.38, 100.95, 110.07, 91.82]
   }

   def minutesPostCapacityWithExtraCapacity() {
      return [91.82, 94.36, 98.29, 98.3258, 98.3258, 98.3258, 98.3258, 98.3258, 98.3258, 98.3258, 98.3258, 83.88]
   }

}
