package com.stano.planner.engine.main.model

import com.stano.planner.engine.main.PlannerModel
import java.time.DayOfWeek
import com.unifocus.framework.datetimerange.DateTimeRange
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.RevenueCenter
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.RevenueCenterPeriod
import com.stano.planner.engine.entities.RevenueCenterPeriodDay
import com.stano.planner.engine.entities.RevenueCenterPeriodStandardSet
import java.time.LocalDate
import java.time.LocalTime
import spock.lang.Specification

public class RetentionCapacityUtilizationProviderTest extends Specification {

   void testFindRetentionCapacityUtilizationNoRevenueCenters() {

      def forecastStructure = Mock(ForecastStructure)
      def plannerModel = Mock(PlannerModel)
      def kbi = Mock(KBI)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      forecastStructure.getRevenueCenters() >> []
      plannerModel.getForecastStructure() >> forecastStructure

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, time)

      then:
      result == null
   }

   void testFindRetentionCapacityUtilizationNoPeriods() {

      def forecastStructure = Mock(ForecastStructure)
      def plannerModel = Mock(PlannerModel)
      def kbi = Mock(KBI)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      def revenueCenter = Mock(RevenueCenter)
      revenueCenter.getRevenueCenterPeriods() >> []

      forecastStructure.getRevenueCenters() >> [revenueCenter]
      plannerModel.getForecastStructure() >> forecastStructure

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, time)

      then:
      result == null
   }

   void testFindRetentionCapacityUtilizationNoMatchingKBIs() {

      def forecastStructure = Mock(ForecastStructure)
      def plannerModel = Mock(PlannerModel)
      def kbi1 = new KBI(ID: 101)
      def kbi2 = new KBI(ID: 201)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      RevenueCenter revenueCenter = new RevenueCenter(revenueCenterPeriods: [new RevenueCenterPeriod(kbi: kbi2,
                                                                                                     revenueCenterPeriodStandardSets: [])])

      forecastStructure.getRevenueCenters() >> [revenueCenter]
      plannerModel.getForecastStructure() >> forecastStructure

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi1, shiftDate, time)

      then:
      result == null
   }

   void testFindRetentionCapacityUtilizationNoDays() {

      def forecastStructure = Mock(ForecastStructure)
      def plannerModel = Mock(PlannerModel)
      def kbi = new KBI(ID: 101)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      RevenueCenter revenueCenter = new RevenueCenter(revenueCenterPeriods: [new RevenueCenterPeriod(kbi: kbi,
                                                                                                     revenueCenterPeriodStandardSets: [])])

      forecastStructure.getRevenueCenters() >> [revenueCenter]
      plannerModel.getForecastStructure() >> forecastStructure
      plannerModel.getStandardSet() >> new StandardSet(id: 99)

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, time)

      then:
      result == null
   }

   void testFindRetentionCapacityUtilizationNoMatchingDayOfWeek() {

      def forecastStructure = Mock(ForecastStructure)
      def plannerModel = Mock(PlannerModel)
      def kbi = new KBI(ID: 101)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      RevenueCenter revenueCenter = new RevenueCenter(revenueCenterPeriods: [new RevenueCenterPeriod(kbi: kbi,
                                                                                                     revenueCenterPeriodStandardSets: [])])

      forecastStructure.getRevenueCenters() >> [revenueCenter]
      plannerModel.getForecastStructure() >> forecastStructure
      plannerModel.getStandardSet() >> new StandardSet(id: 99)

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, time)

      then:
      result == null
   }

   void testFindRetentionCapacityUtilizationNoTimes() {

      StandardSet standardSet = new StandardSet(id: 99)
      def plannerModel = new PlannerModel(standardSet: standardSet)
      def kbi = new KBI(ID: 101)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      RevenueCenter revenueCenter = new RevenueCenter(revenueCenterPeriods: [new RevenueCenterPeriod(kbi: kbi,
                                                      revenueCenterPeriodStandardSets: [new RevenueCenterPeriodStandardSet(standardSet: standardSet,
                                                                                                                           days: [new RevenueCenterPeriodDay(dayOfWeek: DayOfWeek.TUE)])])])

      def forecastStructure = new ForecastStructure([], [revenueCenter])
      plannerModel.forecastStructure = forecastStructure

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, time)

      then:
      result == null
   }

   void testFindRetentionCapacityUtilizationNoMatchingTimes() {

      def forecastStructure = Mock(ForecastStructure)
      def plannerModel = Mock(PlannerModel)
      def kbi = new KBI(ID: 101)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      def revenueCenterPeriodDay = Mock(RevenueCenterPeriodDay)
      revenueCenterPeriodDay.getDayOfWeek() >> DayOfWeek.TUE
      revenueCenterPeriodDay.getStartTime() >> LocalTime.of(9, 0)
      revenueCenterPeriodDay.getEndTime() >> LocalTime.of(23, 0)

      RevenueCenter revenueCenter = new RevenueCenter(revenueCenterPeriods: [new RevenueCenterPeriod(kbi: kbi,
                                                                                                     revenueCenterPeriodStandardSets: [])])

      forecastStructure.getRevenueCenters() >> [revenueCenter]
      plannerModel.getForecastStructure() >> forecastStructure
      plannerModel.getStandardSet() >> new StandardSet(id: 99)

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, time)

      then:
      result == null
   }

   void testFindRetentionCapacityUtilizationTimesMatch() {

      StandardSet standardSet = new StandardSet(id: 99)
      def plannerModel = new PlannerModel(standardSet: standardSet)
      def kbi = new KBI(ID: 101)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def time = LocalTime.of(8, 0)

      def revenueCenterPeriodDay = Mock(RevenueCenterPeriodDay)
      revenueCenterPeriodDay.getDayOfWeek() >> DayOfWeek.TUE
      revenueCenterPeriodDay.getStartTime() >> LocalTime.of(8, 0)
      revenueCenterPeriodDay.getEndTime() >> LocalTime.of(23, 0)
      revenueCenterPeriodDay.getRetention() >> LocalTime.of(0, 45, 0)
      revenueCenterPeriodDay.getCapacity() >> 500
      revenueCenterPeriodDay.getUtilization() >> 85
      revenueCenterPeriodDay.toDateTimeRange(shiftDate) >> DateTimeRange.of(shiftDate.toLocalDateTime(LocalTime.of(8, 0)),
                                                                            shiftDate.toLocalDateTime(LocalTime.of(23, 0)))

      RevenueCenter revenueCenter = new RevenueCenter(revenueCenterPeriods: [new RevenueCenterPeriod(kbi: kbi,
                                                                                                     revenueCenterPeriodStandardSets: [new RevenueCenterPeriodStandardSet(days: [revenueCenterPeriodDay],
                                                                                                                                                                          standardSet: standardSet)])])
      def forecastStructure = new ForecastStructure([], [revenueCenter])
      plannerModel.forecastStructure = forecastStructure

      def retentionCapacityUtilizationProvider = new RetentionCapacityUtilizationProvider()

      when:
      def result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel, kbi, shiftDate, time)

      then:
      result != null
      result.retention == 0.75
      result.capacity == 500
      result.utilization == 0.85
   }
}
