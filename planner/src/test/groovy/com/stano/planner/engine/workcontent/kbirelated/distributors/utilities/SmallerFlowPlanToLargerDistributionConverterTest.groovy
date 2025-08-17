package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorTestValidation
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class SmallerFlowPlanToLargerDistributionConverterTest extends Specification {

   def FlowPatternArrayCreator flowPatternArrayCreator
   def distributorTestValidation
   def dateTimeRange24
   def flowPatternToDistributionFactory


   def setup() {
      flowPatternArrayCreator = new FlowPatternArrayCreator()
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 5, 0), LocalDateTime.of(2013, 9, 26, 11, 00))
      distributorTestValidation = new DistributorTestValidation();
      flowPatternToDistributionFactory = new FlowPatternToDistributionFactory()
   }

   def "test converting 15 minute FlowPattern list into 30 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor15Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF30
      convertedList.get(10).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(10).valuePerPeriod == 27.0
      convertedList.get(11).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(11).valuePerPeriod == 51.0
      convertedList.get(12).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(12).valuePerPeriod == 71.0
      convertedList.get(13).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(13).valuePerPeriod == 75.0
      convertedList.get(14).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(14).valuePerPeriod == 59.0
      convertedList.get(15).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(15).valuePerPeriod == 21.0
      convertedList.get(16).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(16).valuePerPeriod == 27.0
      convertedList.get(17).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(17).valuePerPeriod == 51.0
      convertedList.get(18).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(18).valuePerPeriod == 71.0
      convertedList.get(19).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(19).valuePerPeriod == 75.0
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(20).valuePerPeriod == 59.0
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(21).valuePerPeriod == 21.0
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(22).valuePerPeriod == 0

      608 == distributorTestValidation.totalItems(convertedList)
   }



   def "test converting 10 minute FlowPattern list into 30 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor10Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.get(10).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(10).valuePerPeriod == 52.0
      convertedList.get(11).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(11).valuePerPeriod == 97.0
      convertedList.get(12).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(12).valuePerPeriod == 104.0
      convertedList.get(13).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(13).valuePerPeriod == 51.0
      convertedList.get(14).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(14).valuePerPeriod == 52.0
      convertedList.get(15).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(15).valuePerPeriod == 97.0
      convertedList.get(16).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(16).valuePerPeriod == 104.0
      convertedList.get(17).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(17).valuePerPeriod == 51.0
      convertedList.get(18).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(18).valuePerPeriod == 52.0
      convertedList.get(19).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(19).valuePerPeriod == 97.0
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(20).valuePerPeriod == 104.0
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(21).valuePerPeriod == 51.0
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(22).valuePerPeriod == 0
      912 == distributorTestValidation.totalItems(convertedList)

   }


}
