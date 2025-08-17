package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.KBI
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

class DynamicSpreadProviderTest extends Specification {

   static def kbi1 = new KBI(id: 1)
   static def kbi2 = new KBI(id: 2)
   static def kbi3 = new KBI(id: 3)
   static def kbi4 = new KBI(id: 4)
   static def date1 = ld(2016, 1, 25)
   static def date2 = ld(2016, 1, 26)
   static def k1d1Values = []
   static def k1d2Values = []
   static def k2d1Values = []
   static def k3d2Values = []

   def setupSpec() {
      buildKbiDateValues()
   }

   def "should return a service loaded for a specific Kbi, Date and AssignmentShiftDetail"() {

      given: "a provider with a dynamic spread values map "
      def provider = new DynamicSpreadProvider(buildDynamicSpreadMap())

      and: "an AssignmentShiftDetail that defines the scope of the data required"
      def assignmentShiftDetail = new AssignmentShiftDetail(startTime: startTime, endTime: endTime)
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(dtr(ldt(startDate, assignmentShiftDetail.getStartTime()), ldt(endDate, assignmentShiftDetail.getEndTime())), PeriodLength.FIFTEEN.getMinutesPerPeriod())

      when: " the provider is asked for a service for a specific kbi, date, assignmentShiftDetail and period length"
      def resultService = provider.getService(kbi, dateTimeRangeWithPeriodLength)

      then: "the service has the correct values in it"
      resultService.kbi == kbi
      resultService.shiftDTRangeWithPeriodLength == dateTimeRangeWithPeriodLength
      resultService.dynamicSpreadValues.size() == expectedValues.size()
      resultService.dynamicSpreadValues == expectedValues

      where:
      kbi  | startDate | startTime | endDate | endTime  | expectedValues
      kbi1 | date1     | lt(1, 0)  | date1   | lt(3, 0) | [69, 78, 87, 96, 105, 114, 123, 132]
      kbi1 | date2     | lt(1, 0)  | date2   | lt(3, 0) | [99, 108, 117, 126, 135, 144, 153, 162]
      kbi2 | date1     | lt(1, 0)  | date1   | lt(3, 0) | [129, 138, 147, 156, 165, 174, 183, 192]
      kbi2 | date2     | lt(1, 0)  | date2   | lt(3, 0) | [0, 0, 0, 0, 0, 0, 0, 0]
      kbi4 | date1     | lt(1, 0)  | date1   | lt(3, 0) | [0, 0, 0, 0, 0, 0, 0, 0]
      kbi1 | date1     | lt(23, 0) | date2   | lt(1, 0) | [861, 870, 879, 888, 63, 72, 81, 90]
      kbi2 | date1     | lt(23, 0) | date2   | lt(1, 0) | [921, 930, 939, 948, 0, 0, 0, 0]
      kbi3 | date1     | lt(23, 0) | date2   | lt(1, 0) | [0, 0, 0, 0, 123, 132, 141, 150]
   }

   def buildKbiDateValues() {
      // puts an incrementing values into each of the 3 lists (each with a different seed) so it is easy to confirm the values are being calculated correctly
      def k1d1Seed = 10
      def k1d2Seed = 20
      def k2d1Seed = 30
      def k3d2Seed = 40
      288.times {
         k1d1Values.add(k1d1Seed++)
         k1d2Values.add(k1d2Seed++)
         k2d1Values.add(k2d1Seed++)
         k3d2Values.add(k3d2Seed++)
      }
   }

   def buildDynamicSpreadMap() {
      [(kbi1.id) : [(date1) : k1d1Values, (date2) : k1d2Values], (kbi2.id) : [(date1) : k2d1Values], (kbi3.id) : [(date2) : k3d2Values]]
   }

   def buildDefaultList() {
      def defaultList = []
      288.times {
         defaultList.add(0)
      }
      defaultList
   }
}
