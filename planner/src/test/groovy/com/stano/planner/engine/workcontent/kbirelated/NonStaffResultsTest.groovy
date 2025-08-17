package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class NonStaffResultsTest extends Specification {

   def distributionArray
   def distributionItemListCreator = new DistributionItemListCreator();

   def standardSetterAndGetterTest() {
      def dateTimeRange = new DateTimeRange(LocalDateTime.of(2013, 12, 11, 8, 0), LocalDateTime.of(2013, 12, 11, 16, 0))

      def dateTimeRangeWithPeriodLength1 = new DateTimeRangeWithPeriodLength(dateTimeRange, 30)
      def dateTimeRangeWithPeriodLength2 = new DateTimeRangeWithPeriodLength(dateTimeRange, 15)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength1)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength2)

      def dateTimeRangeWithPeriodLength3 = new DateTimeRangeWithPeriodLength(dateTimeRange, 30)
      def bodyArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength3)


      when:
      def nonStaffResults = new NonStaffResults(array1, bodyArray)

      then:
      nonStaffResults.nonStaffWorkMinutesPerPeriod == array1
      nonStaffResults.nonStaffBodiesAfterBreaksApplied == bodyArray

   }


}
