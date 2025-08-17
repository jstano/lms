package com.stano.planner.engine.main.loader.forecaststructure

import com.stano.planner.engine.main.model.ForecastStructure
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.RevenueCenter
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.RevenueCenterPeriod
import com.stano.planner.engine.entities.RevenueCenterPeriodStandardSet
import java.time.LocalDate
import spock.lang.Specification

public class ForecastStructureTest extends Specification {
   private static final StandardSet standardSet = new StandardSet(id: 1)

   void "should be able to get the kbis and revenue centers"() {

      def kbis = [new KBI(ID: 1, name: "Test KBI")]
      def revenueCenters = [new RevenueCenter()]

      def forecastStructure = new ForecastStructure(kbis, revenueCenters)

      expect:
      forecastStructure.kbis == kbis
      forecastStructure.revenueCenters == revenueCenters
   }

   def "if the KBI is not attached to a revenue center period then isOpen should return true"() {

      def shiftDate = LocalDate.of(2016, 8, 21)
      def kbi = Mock(KBI)
      def kbiValue = 100
      def revenueCenters = [new RevenueCenter(revenueCenterPeriods: [
                               new RevenueCenterPeriod(
                                  kbi: Mock(KBI),
                                  revenueCenterPeriodStandardSets: [
                                     new RevenueCenterPeriodStandardSet(standardSet: standardSet)
                                  ]
                               ),
                               new RevenueCenterPeriod(
                                  kbi: Mock(KBI),
                                  revenueCenterPeriodStandardSets: [
                                     new RevenueCenterPeriodStandardSet(standardSet: standardSet)
                                  ]
                               )]),
                            new RevenueCenter(revenueCenterPeriods: [
                               new RevenueCenterPeriod(
                                  kbi: Mock(KBI),
                                  revenueCenterPeriodStandardSets: [
                                     new RevenueCenterPeriodStandardSet(standardSet: standardSet)
                                  ]
                               ),
                               new RevenueCenterPeriod(
                                  kbi: Mock(KBI),
                                  revenueCenterPeriodStandardSets: [
                                     new RevenueCenterPeriodStandardSet(standardSet: standardSet)
                                  ]
                               )])
                            ]

      def forecastStructure = new ForecastStructure([], revenueCenters)

      expect:
      forecastStructure.kbiIsOpen(kbi, standardSet, shiftDate, kbiValue,)
   }

   def "if the KBI is attached to a revenue center period then kbiIsOpen should return true or false based on the revenueCenterPeriod isOpen method"() {

      def shiftDate = LocalDate.of(2016, 8, 21)
      def kbi = Mock(KBI)
      def kbiValue = 100
      def revenueCenterPeriod = Mock(RevenueCenterPeriod)
      revenueCenterPeriod.getKBI() >> kbi
      revenueCenterPeriod.isOpen(standardSet, shiftDate, kbiValue) >> periodIsOpen
      def revenueCenters = [new RevenueCenter(revenueCenterPeriods: [revenueCenterPeriod])]

      def forecastStructure = new ForecastStructure([], revenueCenters)

      expect:
      forecastStructure.kbiIsOpen(kbi, standardSet, shiftDate, kbiValue,) == expectedResult

      where:
      periodIsOpen | expectedResult
      false        | false
      true         | true
   }
}
