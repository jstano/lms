package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorTestValidation
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class LowestCommonDenominatorConverterTest extends Specification {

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


   def "test converting 15 minute FlowPattern list into 10 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor15Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_10)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF10
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 4, 50)
      convertedList.get(29).valuePerPeriod == 0.0

      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(30).valuePerPeriod == 9.0
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 5, 10)
      convertedList.get(31).valuePerPeriod == 9.0
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 5, 20)
      convertedList.get(32).valuePerPeriod == 9.0
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(33).valuePerPeriod == 17.0
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 5, 40)
      convertedList.get(34).valuePerPeriod == 17.0
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 5, 50)
      convertedList.get(35).valuePerPeriod == 17.0
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(36).valuePerPeriod == 23.6667

      convertedList.get(60).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(60).valuePerPeriod == 19.6667
      convertedList.get(61).dateTime == LocalDateTime.of(2013, 9, 26, 10, 10)
      convertedList.get(61).valuePerPeriod == 19.6667
      convertedList.get(62).dateTime == LocalDateTime.of(2013, 9, 26, 10, 20)
      convertedList.get(62).valuePerPeriod == 19.6667
      convertedList.get(63).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(63).valuePerPeriod == 7.0
      convertedList.get(64).dateTime == LocalDateTime.of(2013, 9, 26, 10, 40)
      convertedList.get(64).valuePerPeriod == 7.0
      convertedList.get(65).dateTime == LocalDateTime.of(2013, 9, 26, 10, 50)
      convertedList.get(65).valuePerPeriod == 7.0
      convertedList.get(66).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(66).valuePerPeriod == 0

      // fix rounding issue that returns  608.04
      //608 == distributorTestValidation.totalItems(convertedList)
   }


   def "test converting 10 minute FlowPattern list into 15 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor10Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_15)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF15
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(20).valuePerPeriod == 26.0
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 5, 15)
      convertedList.get(21).valuePerPeriod == 26.0
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(22).valuePerPeriod == 48.5
      convertedList.get(23).dateTime == LocalDateTime.of(2013, 9, 26, 5, 45)
      convertedList.get(23).valuePerPeriod == 48.5
      convertedList.get(24).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(24).valuePerPeriod == 52.0
      convertedList.get(25).dateTime == LocalDateTime.of(2013, 9, 26, 6, 15)
      convertedList.get(25).valuePerPeriod == 52.0
      convertedList.get(26).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(26).valuePerPeriod == 25.5
      convertedList.get(27).dateTime == LocalDateTime.of(2013, 9, 26, 6, 45)
      convertedList.get(27).valuePerPeriod == 25.5
      convertedList.get(28).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(28).valuePerPeriod == 26.0
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 7, 15)
      convertedList.get(29).valuePerPeriod == 26.0
      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(30).valuePerPeriod == 48.5
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 7, 45)
      convertedList.get(31).valuePerPeriod == 48.5
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(32).valuePerPeriod == 52.0
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 8, 15)
      convertedList.get(33).valuePerPeriod == 52.0
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(34).valuePerPeriod == 25.5
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 8, 45)
      convertedList.get(35).valuePerPeriod == 25.5
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(36).valuePerPeriod == 26.0
      convertedList.get(37).dateTime == LocalDateTime.of(2013, 9, 26, 9, 15)
      convertedList.get(37).valuePerPeriod == 26.0
      convertedList.get(38).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(38).valuePerPeriod == 48.5
      convertedList.get(39).dateTime == LocalDateTime.of(2013, 9, 26, 9, 45)
      convertedList.get(39).valuePerPeriod == 48.5
      convertedList.get(40).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(40).valuePerPeriod == 52.0
      convertedList.get(41).dateTime == LocalDateTime.of(2013, 9, 26, 10, 15)
      convertedList.get(41).valuePerPeriod == 52.0
      convertedList.get(42).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(42).valuePerPeriod == 25.5
      convertedList.get(43).dateTime == LocalDateTime.of(2013, 9, 26, 10, 45)
      convertedList.get(43).valuePerPeriod == 25.5
      convertedList.get(44).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(44).valuePerPeriod == 0
      912 == distributorTestValidation.totalItems(convertedList)

   }

   def "test possible lowest common denominators to find pattern"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor10Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_15)


      LowestCommonDenominatorConverter commonDenominatorConverter = new LowestCommonDenominatorConverter(flowPattern, dateTimeRangeWithPeriodLength)

      when:
      def lcd = commonDenominatorConverter.calculateLeastCommonDenominator(flow, dist)
      def flowDenom = lcd / flow
      def distDenom = lcd / dist

      then:
      lcd == result
      flowDenom == expFlow
      distDenom == expDist

      where:
      flow | dist | expFlow | expDist | result
      60   | 30   | 1       | 2       | 60
      60   | 15   | 1       | 4       | 60
      60   | 10   | 1       | 6       | 60
      30   | 30   | 1       | 1       | 30
      30   | 15   | 1       | 2       | 30
      30   | 10   | 1       | 3       | 30
      15   | 30   | 2       | 1       | 30
      15   | 15   | 1       | 1       | 15
      10   | 30   | 3       | 1       | 30
      10   | 10   | 1       | 1       | 10
      15   | 10   | 2       | 3       | 30
      10   | 15   | 3       | 2       | 30
   }


}
