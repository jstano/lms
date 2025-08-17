package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorTestValidation
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import com.unifocus.framework.numbers.Numbers
import spock.lang.Specification

import java.time.LocalDateTime

public class LargerFlowPlanToSmallerDistributionConverterTest extends Specification {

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


   def "test converting 60 minute FlowPattern list into 30 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenForHour()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF30

      convertedList.get(10).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(10).valuePerPeriod == 6.5
      convertedList.get(11).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(11).valuePerPeriod == 6.5
      convertedList.get(12).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(12).valuePerPeriod == 12.5
      convertedList.get(13).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(13).valuePerPeriod == 12.5
      convertedList.get(14).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(14).valuePerPeriod == 17.5
      convertedList.get(15).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(15).valuePerPeriod == 17.5
      convertedList.get(16).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(16).valuePerPeriod == 18.5
      convertedList.get(17).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(17).valuePerPeriod == 18.5
      convertedList.get(18).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(18).valuePerPeriod == 14.5
      convertedList.get(19).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(19).valuePerPeriod == 14.5
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(20).valuePerPeriod == 5.0
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(21).valuePerPeriod == 5.0
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(22).valuePerPeriod == 0
   }

   def "test converting 60 minute FlowPattern list into 15 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenForHour()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_15)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF15

      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(20).valuePerPeriod == 3.25
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 5, 15)
      convertedList.get(21).valuePerPeriod == 3.25
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(22).valuePerPeriod == 3.25
      convertedList.get(23).dateTime == LocalDateTime.of(2013, 9, 26, 5, 45)
      convertedList.get(23).valuePerPeriod == 3.25
      convertedList.get(24).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(24).valuePerPeriod == 6.25
      convertedList.get(25).dateTime == LocalDateTime.of(2013, 9, 26, 6, 15)
      convertedList.get(25).valuePerPeriod == 6.25
      convertedList.get(26).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(26).valuePerPeriod == 6.25
      convertedList.get(27).dateTime == LocalDateTime.of(2013, 9, 26, 6, 45)
      convertedList.get(27).valuePerPeriod == 6.25
      convertedList.get(28).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(28).valuePerPeriod == 8.75
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 7, 15)
      convertedList.get(29).valuePerPeriod == 8.75
      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(30).valuePerPeriod == 8.75
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 7, 45)
      convertedList.get(31).valuePerPeriod == 8.75
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(32).valuePerPeriod == 9.25
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 8, 15)
      convertedList.get(33).valuePerPeriod == 9.25
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(34).valuePerPeriod == 9.25
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 8, 45)
      convertedList.get(35).valuePerPeriod == 9.25
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(36).valuePerPeriod == 7.25
      convertedList.get(37).dateTime == LocalDateTime.of(2013, 9, 26, 9, 15)
      convertedList.get(37).valuePerPeriod == 7.25
      convertedList.get(38).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(38).valuePerPeriod == 7.25
      convertedList.get(39).dateTime == LocalDateTime.of(2013, 9, 26, 9, 45)
      convertedList.get(39).valuePerPeriod == 7.25
      convertedList.get(40).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(40).valuePerPeriod == 2.5
      convertedList.get(41).dateTime == LocalDateTime.of(2013, 9, 26, 10, 15)
      convertedList.get(41).valuePerPeriod == 2.5
      convertedList.get(42).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(42).valuePerPeriod == 2.5
      convertedList.get(43).dateTime == LocalDateTime.of(2013, 9, 26, 10, 45)
      convertedList.get(43).valuePerPeriod == 2.5
      convertedList.get(44).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(44).valuePerPeriod == 0
      149 == distributorTestValidation.totalItems(convertedList)
   }

   def "test converting 60 minute FlowPattern list into 10 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenForHour()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_10)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF10


      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 4, 50)
      convertedList.get(29).valuePerPeriod == 0.0

      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(30).valuePerPeriod == 2.1667
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 5, 10)
      convertedList.get(31).valuePerPeriod == 2.1667
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 5, 20)
      convertedList.get(32).valuePerPeriod == 2.1667
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(33).valuePerPeriod == 2.1667
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 5, 40)
      convertedList.get(34).valuePerPeriod == 2.1667
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 5, 50)
      convertedList.get(35).valuePerPeriod == 2.1667
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(36).valuePerPeriod == 4.1667

      convertedList.get(60).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(60).valuePerPeriod == 1.6667
      convertedList.get(61).dateTime == LocalDateTime.of(2013, 9, 26, 10, 10)
      convertedList.get(61).valuePerPeriod == 1.6667
      convertedList.get(62).dateTime == LocalDateTime.of(2013, 9, 26, 10, 20)
      convertedList.get(62).valuePerPeriod == 1.6667
      convertedList.get(63).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(63).valuePerPeriod == 1.6667
      convertedList.get(64).dateTime == LocalDateTime.of(2013, 9, 26, 10, 40)
      convertedList.get(64).valuePerPeriod == 1.6667
      convertedList.get(65).dateTime == LocalDateTime.of(2013, 9, 26, 10, 50)
      convertedList.get(65).valuePerPeriod == 1.6667
      convertedList.get(66).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(66).valuePerPeriod == 0

      149.0008 == Numbers.roundRawHours(distributorTestValidation.totalItems(convertedList))
   }

   def "test converting 30 minute FlowPattern list into 30 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor30Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)


      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF30

      convertedList.get(10).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(10).valuePerPeriod == 13
      convertedList.get(11).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(11).valuePerPeriod == 14.0
      convertedList.get(12).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(12).valuePerPeriod == 25.0
      convertedList.get(13).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(13).valuePerPeriod == 26.0
      convertedList.get(14).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(14).valuePerPeriod == 35.0
      convertedList.get(15).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(15).valuePerPeriod == 36.0
      convertedList.get(16).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(16).valuePerPeriod == 37.0
      convertedList.get(17).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(17).valuePerPeriod == 38.0
      convertedList.get(18).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(18).valuePerPeriod == 29.0
      convertedList.get(19).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(19).valuePerPeriod == 30.0
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(20).valuePerPeriod == 10.0
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(21).valuePerPeriod == 11.0
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(22).valuePerPeriod == 0

      304 == distributorTestValidation.totalItems(convertedList)
   }

   def "test converting 30 minute FlowPattern list into 15 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor30Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_15)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)


      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF15

      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(20).valuePerPeriod == 6.5
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 5, 15)
      convertedList.get(21).valuePerPeriod == 6.5
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(22).valuePerPeriod == 7.0
      convertedList.get(23).dateTime == LocalDateTime.of(2013, 9, 26, 5, 45)
      convertedList.get(23).valuePerPeriod == 7.0
      convertedList.get(24).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(24).valuePerPeriod == 12.5
      convertedList.get(25).dateTime == LocalDateTime.of(2013, 9, 26, 6, 15)
      convertedList.get(25).valuePerPeriod == 12.5
      convertedList.get(26).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(26).valuePerPeriod == 13
      convertedList.get(27).dateTime == LocalDateTime.of(2013, 9, 26, 6, 45)
      convertedList.get(27).valuePerPeriod == 13
      convertedList.get(28).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(28).valuePerPeriod == 17.5
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 7, 15)
      convertedList.get(29).valuePerPeriod == 17.5
      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(30).valuePerPeriod == 18
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 7, 45)
      convertedList.get(31).valuePerPeriod == 18.0
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(32).valuePerPeriod == 18.5
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 8, 15)
      convertedList.get(33).valuePerPeriod == 18.5
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(34).valuePerPeriod == 19
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 8, 45)
      convertedList.get(35).valuePerPeriod == 19
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(36).valuePerPeriod == 14.5
      convertedList.get(37).dateTime == LocalDateTime.of(2013, 9, 26, 9, 15)
      convertedList.get(37).valuePerPeriod == 14.5
      convertedList.get(38).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(38).valuePerPeriod == 15
      convertedList.get(39).dateTime == LocalDateTime.of(2013, 9, 26, 9, 45)
      convertedList.get(39).valuePerPeriod == 15
      convertedList.get(40).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(40).valuePerPeriod == 5
      convertedList.get(41).dateTime == LocalDateTime.of(2013, 9, 26, 10, 15)
      convertedList.get(41).valuePerPeriod == 5.0
      convertedList.get(42).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(42).valuePerPeriod == 5.5
      convertedList.get(43).dateTime == LocalDateTime.of(2013, 9, 26, 10, 45)
      convertedList.get(43).valuePerPeriod == 5.5
      convertedList.get(44).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(44).valuePerPeriod == 0
      304 == distributorTestValidation.totalItems(convertedList)
   }

   def "test converting 30 minutes FlowPattern list into 10 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor30Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_10)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF10


      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 4, 50)
      convertedList.get(29).valuePerPeriod == 0.0

      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(30).valuePerPeriod == 4.3333
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 5, 10)
      convertedList.get(31).valuePerPeriod == 4.3333
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 5, 20)
      convertedList.get(32).valuePerPeriod == 4.3334
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(33).valuePerPeriod == 4.6667
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 5, 40)
      convertedList.get(34).valuePerPeriod == 4.6667
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 5, 50)
      convertedList.get(35).valuePerPeriod == 4.6667
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(36).valuePerPeriod == 8.3333

      convertedList.get(60).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(60).valuePerPeriod == 3.3333
      convertedList.get(61).dateTime == LocalDateTime.of(2013, 9, 26, 10, 10)
      convertedList.get(61).valuePerPeriod == 3.3333
      convertedList.get(62).dateTime == LocalDateTime.of(2013, 9, 26, 10, 20)
      convertedList.get(62).valuePerPeriod == 3.3334
      convertedList.get(63).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(63).valuePerPeriod == 3.6667
      convertedList.get(64).dateTime == LocalDateTime.of(2013, 9, 26, 10, 40)
      convertedList.get(64).valuePerPeriod == 3.6667
      convertedList.get(65).dateTime == LocalDateTime.of(2013, 9, 26, 10, 50)
      convertedList.get(65).valuePerPeriod == 3.6667
      convertedList.get(66).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(66).valuePerPeriod == 0
      304.0006 == Numbers.roundRawHours(distributorTestValidation.totalItems(convertedList))
   }


   def "test converting 15 minute FlowPattern list into 15 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor15Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_15)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF15
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(20).valuePerPeriod == 13.0
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 5, 15)
      convertedList.get(21).valuePerPeriod == 14.0
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(22).valuePerPeriod == 25.0
      convertedList.get(23).dateTime == LocalDateTime.of(2013, 9, 26, 5, 45)
      convertedList.get(23).valuePerPeriod == 26.0
      convertedList.get(24).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(24).valuePerPeriod == 35.0
      convertedList.get(25).dateTime == LocalDateTime.of(2013, 9, 26, 6, 15)
      convertedList.get(25).valuePerPeriod == 36.0
      convertedList.get(26).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(26).valuePerPeriod == 37.0
      convertedList.get(27).dateTime == LocalDateTime.of(2013, 9, 26, 6, 45)
      convertedList.get(27).valuePerPeriod == 38.0
      convertedList.get(28).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(28).valuePerPeriod == 29.0
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 7, 15)
      convertedList.get(29).valuePerPeriod == 30.0
      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(30).valuePerPeriod == 10.0
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 7, 45)
      convertedList.get(31).valuePerPeriod == 11.0
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(32).valuePerPeriod == 13.0
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 8, 15)
      convertedList.get(33).valuePerPeriod == 14.0
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(34).valuePerPeriod == 25.0
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 8, 45)
      convertedList.get(35).valuePerPeriod == 26.0
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(36).valuePerPeriod == 35.0
      convertedList.get(37).dateTime == LocalDateTime.of(2013, 9, 26, 9, 15)
      convertedList.get(37).valuePerPeriod == 36.0
      convertedList.get(38).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(38).valuePerPeriod == 37.0
      convertedList.get(39).dateTime == LocalDateTime.of(2013, 9, 26, 9, 45)
      convertedList.get(39).valuePerPeriod == 38.0
      convertedList.get(40).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(40).valuePerPeriod == 29.0
      convertedList.get(41).dateTime == LocalDateTime.of(2013, 9, 26, 10, 15)
      convertedList.get(41).valuePerPeriod == 30.0
      convertedList.get(42).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(42).valuePerPeriod == 10.0
      convertedList.get(43).dateTime == LocalDateTime.of(2013, 9, 26, 10, 45)
      convertedList.get(43).valuePerPeriod == 11.0
      convertedList.get(44).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(44).valuePerPeriod == 0
      608 == distributorTestValidation.totalItems(convertedList)
   }

   def "test converting 10 minute FlowPattern list into 10 minute DistributionItem list"() {
      def flowPattern = flowPatternArrayCreator.buildFlowPattenFor10Minutes()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_10)

      when:
      def convertedList = flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, dateTimeRangeWithPeriodLength)

      then:
      convertedList.size() == PlannerArraySizeConstants.TWODAYSOF10
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 4, 50)
      convertedList.get(29).valuePerPeriod == 0.0

      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 5, 0)
      convertedList.get(30).valuePerPeriod == 13
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 5, 10)
      convertedList.get(31).valuePerPeriod == 14.0
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 5, 20)
      convertedList.get(32).valuePerPeriod == 25.0
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 5, 30)
      convertedList.get(33).valuePerPeriod == 26.0
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 5, 40)
      convertedList.get(34).valuePerPeriod == 35.0
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 5, 50)
      convertedList.get(35).valuePerPeriod == 36.0
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 6, 0)
      convertedList.get(36).valuePerPeriod == 37.0

      convertedList.get(60).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(60).valuePerPeriod == 37.0
      convertedList.get(61).dateTime == LocalDateTime.of(2013, 9, 26, 10, 10)
      convertedList.get(61).valuePerPeriod == 38.0
      convertedList.get(62).dateTime == LocalDateTime.of(2013, 9, 26, 10, 20)
      convertedList.get(62).valuePerPeriod == 29.0
      convertedList.get(63).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(63).valuePerPeriod == 30.0
      convertedList.get(64).dateTime == LocalDateTime.of(2013, 9, 26, 10, 40)
      convertedList.get(64).valuePerPeriod == 10.0
      convertedList.get(65).dateTime == LocalDateTime.of(2013, 9, 26, 10, 50)
      convertedList.get(65).valuePerPeriod == 11.0
      convertedList.get(66).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(66).valuePerPeriod == 0

      912 == distributorTestValidation.totalItems(convertedList)
   }


}
