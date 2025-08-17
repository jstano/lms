package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.RevenueCenter
import com.stano.planner.engine.entities.RevenueCenterPeriod
import com.stano.planner.engine.entities.RevenueCenterPeriodDay
import com.stano.planner.engine.entities.RevenueCenterPeriodStandardSet
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ForecastStructure
import com.stano.planner.engine.main.model.RetentionCapacityUtilization
import com.stano.planner.engine.main.model.RetentionCapacityUtilizationProvider
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.FlowPatternArrayCreator
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.FlowPatternToDistributionFactory
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

public class FlowPlanRetentionDistributorTest extends Specification {

   FlowPatternArrayCreator flowPatternArrayCreator = new FlowPatternArrayCreator()
   DistributorTestValidation distributorTestValidation = new DistributorTestValidation()
   def flowPatternToDistributionFactory = new FlowPatternToDistributionFactory()
   def distributionItemListCreator = new DistributionItemListCreator()

   def kbi = new KBI(ID: 101)
   def percents15 = [4.7, 3.96, 6.17, 4.99, 11.45, 9.54, 8.81, 7.49, 13.51, 8.37, 7.05, 4.99, 7.49, 1.47]

   def "test retention is applied correctly for various scenarios"() {

      def shiftDate = LocalDate.of(2013, 7, 24)
      def startTime = LocalTime.of(18, 30)
      def endTime = LocalTime.of(22, 0)
      def dateTimeRange = DateTimeRange.of(shiftDate.toLocalDateTime(startTime), shiftDate.toLocalDateTime(endTime))
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(dateTimeRange, periodLength)

      def kbi = new KBI(ID: 101)
      def plannerModel = Mock(PlannerModel)

      def retentionCapacityUtilization = new RetentionCapacityUtilization(retentionHours, 0, 0.0)
      retentionCapacityUtilization.getRetention() >> retentionHours

      def retentionCapacityUtilizationProvider = Mock(RetentionCapacityUtilizationProvider)
      retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, _) >> retentionCapacityUtilization

      def percents30 = [8.66, 11.16, 20.99, 16.3, 21.88, 12.04, 8.96]

      def flowPattern
      def expectedArraySize

      if (periodLength == 15) {
         flowPattern = buildFlowPattern(percents15, startIndex, endIndex, PlannerArraySizeConstants.ONEDAYSOF15)
         expectedArraySize = PlannerArraySizeConstants.TWODAYSOF15
      }
      else if (periodLength == 30) {
         flowPattern = buildFlowPattern(percents30, startIndex, endIndex, PlannerArraySizeConstants.ONEDAYSOF30)
         expectedArraySize = PlannerArraySizeConstants.TWODAYSOF30
      }

      def flowPatternPeriods = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      def flowPlanRetentionDistributor = new FlowPlanRetentionDistributor(retentionCapacityUtilizationProvider: retentionCapacityUtilizationProvider)
      flowPlanRetentionDistributor.distributionItemListCreator = distributionItemListCreator
      flowPlanRetentionDistributor.retentionCapacityUtilizationProvider = retentionCapacityUtilizationProvider

      when:
      def flowPatternWithRetention = flowPlanRetentionDistributor.applyRetentionToList(flowPatternPeriods,
                                                                                       plannerModel,
                                                                                       kbi,
                                                                                       periodLength)

      then:
      flowPatternWithRetention.size() == expectedArraySize

      0.upto(startIndex - 1) {
         assert flowPatternWithRetention[it].valuePerPeriod == 0.0
      }

      startIndex.upto(startIndex + retentionPercents.size() - 1) {
         assert flowPatternWithRetention[it].valuePerPeriod == retentionPercents[it - startIndex]
      }

      (startIndex + retentionPercents.size()).upto(flowPatternWithRetention.size() - 1) {
         assert flowPatternWithRetention[it].valuePerPeriod == 0.0
      }

      retentionPercents.sum() == TDouble.roundPercent(distributorTestValidation.totalItems(flowPatternWithRetention))

      where:
      periodLength | startIndex | endIndex | retentionHours | retentionPercents
      15           | 74         | 87       | 0.0            | [4.7, 3.96, 6.17, 4.99, 11.45, 9.54, 8.81, 7.49, 13.51, 8.37, 7.05, 4.99, 7.49, 1.47]
      15           | 74         | 87       | 0.25           | [4.7, 3.96, 6.17, 4.99, 11.45, 9.54, 8.81, 7.49, 13.51, 8.37, 7.05, 4.99, 7.49, 1.47]
      15           | 74         | 87       | 0.5            | [4.7, 8.66, 10.13, 11.16, 16.44, 20.99, 18.35, 16.3, 21.0, 21.88, 15.42, 12.04, 12.48, 8.96, 1.47]
      15           | 74         | 87       | 0.75           | [4.7, 8.66, 14.83, 15.12, 22.61, 25.98, 29.8, 25.84, 29.81, 29.37, 28.93, 20.41, 19.53, 13.95, 8.96, 1.47]
      15           | 74         | 87       | 1.0            | [4.7, 8.66, 14.83, 19.82, 26.57, 32.15, 34.79, 37.29, 39.35, 38.18, 36.42, 33.92, 27.9, 21.0, 13.95, 8.96, 1.47]
      15           | 74         | 87       | 1.25           | [4.7, 8.66, 14.83, 19.82, 31.27, 36.11, 40.96, 42.28, 50.8, 47.72, 45.23, 41.41, 41.41, 29.37, 21.0, 13.95, 8.96, 1.47]
      15           | 74         | 87       | 1.5            | [4.7, 8.66, 14.83, 19.82, 31.27, 40.81, 44.92, 48.45, 55.79, 59.17, 54.77, 50.22, 48.9, 42.88, 29.37, 21.0, 13.95, 8.96, 1.47]
      15           | 74         | 87       | 1.75           | [4.7, 8.66, 14.83, 19.82, 31.27, 40.81, 49.62, 52.41, 61.96, 64.16, 66.22, 59.76, 57.71, 50.37, 42.88, 29.37, 21.0, 13.95, 8.96, 1.47]
      15           | 74         | 87       | 2.0            | [4.7, 8.66, 14.83, 19.82, 31.27, 40.81, 49.62, 57.11, 65.92, 70.33, 71.21, 71.21, 67.25, 59.18, 50.37, 42.88, 29.37, 21.0, 13.95, 8.96, 1.47]

      30           | 37         | 43       | 0.0            | [8.66, 11.16, 20.99, 16.3, 21.88, 12.04, 8.96]
      30           | 37         | 43       | 0.25           | [8.66, 11.16, 20.99, 16.3, 21.88, 12.04, 8.96]
      30           | 37         | 43       | 0.5            | [8.66, 11.16, 20.99, 16.3, 21.88, 12.04, 8.96]
      30           | 37         | 43       | 0.75           | [8.66, 19.82, 32.15, 37.29, 38.18, 33.92, 21.0, 8.96]
      30           | 37         | 43       | 1.0            | [8.66, 19.82, 32.15, 37.29, 38.18, 33.92, 21.0, 8.96]
      30           | 37         | 43       | 1.25           | [8.66, 19.82, 40.81, 48.45, 59.17, 50.22, 42.88, 21.0, 8.96]
      30           | 37         | 43       | 1.5            | [8.66, 19.82, 40.81, 48.45, 59.17, 50.22, 42.88, 21.0, 8.96]
      30           | 37         | 43       | 1.75           | [8.66, 19.82, 40.81, 57.11, 70.33, 71.21, 59.18, 42.88, 21.0, 8.96]
      30           | 37         | 43       | 2.0            | [8.66, 19.82, 40.81, 57.11, 70.33, 71.21, 59.18, 42.88, 21.0, 8.96]
   }

   def "ensure that retention starts correctly and is carried forward for the correct number of periods after the retention range ends"() {

      StandardSet standardSet = new StandardSet(id: 99)
      def kbi = new KBI(ID: 101)

      def revenueCenter = new RevenueCenter(revenueCenterPeriods: [new RevenueCenterPeriod(kbi: kbi,
                                                                                           revenueCenterPeriodStandardSets: [new RevenueCenterPeriodStandardSet(standardSet: standardSet,
                                                                                                                                                                days: [new RevenueCenterPeriodDay(dayOfWeek: DayOfWeek.THU,
                                                                                                                                                                                                  startTime: LocalTime.of(19, 30, 0), endTime: retentionEnd,
                                                                                                                                                                                                  retention: LocalTime.of(0, 45, 0))])])])

      def forecastStructure = new ForecastStructure([], [revenueCenter])

      def plannerModel = new PlannerModel(forecastStructure: forecastStructure, standardSet: standardSet)

      def shiftDate = LocalDate.of(2015, 10, 22)
      def startTime = LocalTime.of(18, 30)
      def endTime = LocalTime.of(22, 0)
      def dateTimeRange = DateTimeRange.of(shiftDate.toLocalDateTime(startTime), shiftDate.toLocalDateTime(endTime))
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(dateTimeRange, 15)

      def flowPattern = buildFlowPattern(percents15, 74, 87, PlannerArraySizeConstants.ONEDAYSOF15)
      def flowPatternPeriods = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      def flowPlanRetentionDistributor = new FlowPlanRetentionDistributor()
      flowPlanRetentionDistributor.distributionItemListCreator = distributionItemListCreator
      flowPlanRetentionDistributor.retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider();

      when:
      def flowPatternWithRetention = flowPlanRetentionDistributor.applyRetentionToList(flowPatternPeriods, plannerModel, kbi, 15)

      then:
      0.upto(73) {
         assert flowPatternWithRetention[it].valuePerPeriod == 0.0
      }

      74.upto(89) {
         assert flowPatternWithRetention[it].valuePerPeriod == expectedResult[it - 74]
      }

      (90).upto(PlannerArraySizeConstants.TWODAYSOF15 - 1) {
         assert flowPatternWithRetention[it].valuePerPeriod == 0.0
      }
      where:
      retentionEnd | expectedResult
      lt(22, 0)    | [4.7, 3.96, 6.17, 4.99, 11.45, 20.99, 29.8, 25.84, 29.81, 29.37, 28.93, 20.41, 19.53, 13.95, 8.96, 1.47]
      lt(21, 0)    | [4.7, 3.96, 6.17, 4.99, 11.45, 20.99, 29.8, 25.84, 29.81, 29.37, 28.93, 13.36, 7.49, 1.47, 0, 0]
   }

   def buildFlowPattern(percents, startIndex, endIndex, periodCount) {

      def flowPattern = new FlowPattern(name: "Test")

      flowPattern.getFlowPatternPeriod().addAll(flowPatternArrayCreator.buildEmptyFlowPatternPeriod(startIndex))

      flowPattern.getFlowPatternPeriod().addAll(flowPatternArrayCreator.buildPopulatedFlowPeriods(percents))

      flowPattern.getFlowPatternPeriod().addAll(flowPatternArrayCreator.buildEmptyFlowPatternPeriod(periodCount - endIndex - 1))

      return flowPattern
   }
}
