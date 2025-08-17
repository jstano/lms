package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.SpreadStandardValue
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorTestValidation
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Shared
import spock.lang.Specification

import java.time.LocalDateTime

public class SpreadValuesToDistributionConverterTest extends Specification {

   def SpreadValuesArrayCreator spreadValuesArrayCreator
   def dateTimeRange24
   def distributorTestValidation
   def spreadValuesToDistributionConverter = new SpreadValuesToDistributionConverter()
   def distributionItemListCreator = new DistributionItemListCreator()

   @Shared SpreadStandardValue spreadStandardValues = new SpreadStandardValue()
   def allDay = []

   def setup() {

      spreadValuesArrayCreator = new SpreadValuesArrayCreator()
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 7, 0), LocalDateTime.of(2013, 9, 26, 12, 00))
      distributorTestValidation = new DistributorTestValidation();

      allDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(84, 0))
      allDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(6, 3))
      allDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(12, 4))
      allDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(18, 5))
      allDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(18, 6))
      allDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(6, 5))
      allDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(144, 0))
      spreadStandardValues.setSpreadValues(allDay)

      spreadValuesToDistributionConverter.distributionItemListCreator = distributionItemListCreator
   }

   def "convert a list of spreadStandardValues for 7am to noon into DisributionItem list of 10 minute increments "() {
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 10)

      when:
      def convertedList = spreadValuesToDistributionConverter.convertSpreadValuesToDistributionItemList(spreadStandardValues,
                                                                                                        dateTimeRangeWithPeriodLength)

      then:
      convertedList.get(41).dateTime == LocalDateTime.of(2013, 9, 26, 6, 50)
      convertedList.get(41).valuePerPeriod == 0.0

      convertedList.get(42).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(42).valuePerPeriod == 30
      convertedList.get(43).dateTime == LocalDateTime.of(2013, 9, 26, 7, 10)
      convertedList.get(43).valuePerPeriod == 30
      convertedList.get(44).dateTime == LocalDateTime.of(2013, 9, 26, 7, 20)
      convertedList.get(44).valuePerPeriod == 30
      convertedList.get(45).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(45).valuePerPeriod == 40
      convertedList.get(46).dateTime == LocalDateTime.of(2013, 9, 26, 7, 40)
      convertedList.get(46).valuePerPeriod == 40
      convertedList.get(47).dateTime == LocalDateTime.of(2013, 9, 26, 7, 50)
      convertedList.get(47).valuePerPeriod == 40
      convertedList.get(48).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(48).valuePerPeriod == 40

      convertedList.get(60).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(60).valuePerPeriod == 60
      convertedList.get(61).dateTime == LocalDateTime.of(2013, 9, 26, 10, 10)
      convertedList.get(61).valuePerPeriod == 60
      convertedList.get(62).dateTime == LocalDateTime.of(2013, 9, 26, 10, 20)
      convertedList.get(62).valuePerPeriod == 60
      convertedList.get(63).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(63).valuePerPeriod == 60
      convertedList.get(64).dateTime == LocalDateTime.of(2013, 9, 26, 10, 40)
      convertedList.get(64).valuePerPeriod == 60
      convertedList.get(65).dateTime == LocalDateTime.of(2013, 9, 26, 10, 50)
      convertedList.get(65).valuePerPeriod == 60
      convertedList.get(66).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(66).valuePerPeriod == 60
      convertedList.get(69).dateTime == LocalDateTime.of(2013, 9, 26, 11, 30)
      convertedList.get(69).valuePerPeriod == 50
      convertedList.get(72).dateTime == LocalDateTime.of(2013, 9, 26, 12, 0)
      convertedList.get(72).valuePerPeriod == 0
      1470.0 == distributorTestValidation.totalItems(convertedList)

   }


   def "convert a list of spreadStandardValues for 7am to noon into DisributionItem list of 15 minute increments "() {
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 15)

      when:
      def convertedList = spreadValuesToDistributionConverter.convertSpreadValuesToDistributionItemList(spreadStandardValues,
                                                                                                        dateTimeRangeWithPeriodLength)

      then:
      convertedList.get(27).dateTime == LocalDateTime.of(2013, 9, 26, 6, 45)
      convertedList.get(27).valuePerPeriod == 0
      convertedList.get(28).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(28).valuePerPeriod == 45.0
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 7, 15)
      convertedList.get(29).valuePerPeriod == 45.0
      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(30).valuePerPeriod == 60.0
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 7, 45)
      convertedList.get(31).valuePerPeriod == 60.0
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(32).valuePerPeriod == 60.0
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 8, 15)
      convertedList.get(33).valuePerPeriod == 60.0
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(34).valuePerPeriod == 75.0
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 8, 45)
      convertedList.get(35).valuePerPeriod == 75.0
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(36).valuePerPeriod == 75.0
      convertedList.get(37).dateTime == LocalDateTime.of(2013, 9, 26, 9, 15)
      convertedList.get(37).valuePerPeriod == 75.0
      convertedList.get(38).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(38).valuePerPeriod == 75.0
      convertedList.get(39).dateTime == LocalDateTime.of(2013, 9, 26, 9, 45)
      convertedList.get(39).valuePerPeriod == 75.0
      convertedList.get(40).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(40).valuePerPeriod == 90.0
      convertedList.get(41).dateTime == LocalDateTime.of(2013, 9, 26, 10, 15)
      convertedList.get(41).valuePerPeriod == 90.0
      convertedList.get(42).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(42).valuePerPeriod == 90.0
      convertedList.get(43).dateTime == LocalDateTime.of(2013, 9, 26, 10, 45)
      convertedList.get(43).valuePerPeriod == 90.0
      convertedList.get(44).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(44).valuePerPeriod == 90.0
      convertedList.get(45).dateTime == LocalDateTime.of(2013, 9, 26, 11, 15)
      convertedList.get(45).valuePerPeriod == 90.0
      convertedList.get(46).dateTime == LocalDateTime.of(2013, 9, 26, 11, 30)
      convertedList.get(46).valuePerPeriod == 75.0
      convertedList.get(47).dateTime == LocalDateTime.of(2013, 9, 26, 11, 45)
      convertedList.get(47).valuePerPeriod == 75.0
      convertedList.get(48).dateTime == LocalDateTime.of(2013, 9, 26, 12, 0)
      convertedList.get(48).valuePerPeriod == 0.0
      1470.0 == distributorTestValidation.totalItems(convertedList)
   }

   def "convert a list of spreadStandardValues for 7am to noon into DisributionItem list of 30 minute increments "() {
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 30)

      when:
      def convertedList = spreadValuesToDistributionConverter.convertSpreadValuesToDistributionItemList(spreadStandardValues,
                                                                                                        dateTimeRangeWithPeriodLength)

      then:
      convertedList.get(13).dateTime == LocalDateTime.of(2013, 9, 26, 6, 30)
      convertedList.get(13).valuePerPeriod == 0.0
      convertedList.get(14).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(14).valuePerPeriod == 90.0
      convertedList.get(15).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(15).valuePerPeriod == 120.0
      convertedList.get(16).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(16).valuePerPeriod == 120.0
      convertedList.get(17).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(17).valuePerPeriod == 150.0
      convertedList.get(18).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(18).valuePerPeriod == 150.0
      convertedList.get(19).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(19).valuePerPeriod == 150.0
      convertedList.get(20).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(20).valuePerPeriod == 180.0
      convertedList.get(21).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(21).valuePerPeriod == 180.0
      convertedList.get(22).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(22).valuePerPeriod == 180.0
      convertedList.get(23).dateTime == LocalDateTime.of(2013, 9, 26, 11, 30)
      convertedList.get(23).valuePerPeriod == 150.0
      convertedList.get(24).dateTime == LocalDateTime.of(2013, 9, 26, 12, 0)
      convertedList.get(24).valuePerPeriod == 0
      1470.0 == distributorTestValidation.totalItems(convertedList)
   }

   def testNullSpreadValues() {

      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 15)

      def nullDay = []
      nullDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(84, null))
      nullDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(6, 3))
      nullDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(12, 4))
      nullDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(18, 5))
      nullDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(18, 6))
      nullDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(6, 5))
      nullDay.addAll(spreadValuesArrayCreator.buildListIncrementsOf5(144, null))
      spreadStandardValues.setSpreadValues(nullDay)

      spreadValuesToDistributionConverter.distributionItemListCreator = distributionItemListCreator

      when:
      def convertedList = spreadValuesToDistributionConverter.convertSpreadValuesToDistributionItemList(spreadStandardValues,
                                                                                                        dateTimeRangeWithPeriodLength)

      then:
      convertedList.get(27).dateTime == LocalDateTime.of(2013, 9, 26, 6, 45)
      convertedList.get(27).valuePerPeriod == 0
      convertedList.get(28).dateTime == LocalDateTime.of(2013, 9, 26, 7, 0)
      convertedList.get(28).valuePerPeriod == 45.0
      convertedList.get(29).dateTime == LocalDateTime.of(2013, 9, 26, 7, 15)
      convertedList.get(29).valuePerPeriod == 45.0
      convertedList.get(30).dateTime == LocalDateTime.of(2013, 9, 26, 7, 30)
      convertedList.get(30).valuePerPeriod == 60.0
      convertedList.get(31).dateTime == LocalDateTime.of(2013, 9, 26, 7, 45)
      convertedList.get(31).valuePerPeriod == 60.0
      convertedList.get(32).dateTime == LocalDateTime.of(2013, 9, 26, 8, 0)
      convertedList.get(32).valuePerPeriod == 60.0
      convertedList.get(33).dateTime == LocalDateTime.of(2013, 9, 26, 8, 15)
      convertedList.get(33).valuePerPeriod == 60.0
      convertedList.get(34).dateTime == LocalDateTime.of(2013, 9, 26, 8, 30)
      convertedList.get(34).valuePerPeriod == 75.0
      convertedList.get(35).dateTime == LocalDateTime.of(2013, 9, 26, 8, 45)
      convertedList.get(35).valuePerPeriod == 75.0
      convertedList.get(36).dateTime == LocalDateTime.of(2013, 9, 26, 9, 0)
      convertedList.get(36).valuePerPeriod == 75.0
      convertedList.get(37).dateTime == LocalDateTime.of(2013, 9, 26, 9, 15)
      convertedList.get(37).valuePerPeriod == 75.0
      convertedList.get(38).dateTime == LocalDateTime.of(2013, 9, 26, 9, 30)
      convertedList.get(38).valuePerPeriod == 75.0
      convertedList.get(39).dateTime == LocalDateTime.of(2013, 9, 26, 9, 45)
      convertedList.get(39).valuePerPeriod == 75.0
      convertedList.get(40).dateTime == LocalDateTime.of(2013, 9, 26, 10, 0)
      convertedList.get(40).valuePerPeriod == 90.0
      convertedList.get(41).dateTime == LocalDateTime.of(2013, 9, 26, 10, 15)
      convertedList.get(41).valuePerPeriod == 90.0
      convertedList.get(42).dateTime == LocalDateTime.of(2013, 9, 26, 10, 30)
      convertedList.get(42).valuePerPeriod == 90.0
      convertedList.get(43).dateTime == LocalDateTime.of(2013, 9, 26, 10, 45)
      convertedList.get(43).valuePerPeriod == 90.0
      convertedList.get(44).dateTime == LocalDateTime.of(2013, 9, 26, 11, 0)
      convertedList.get(44).valuePerPeriod == 90.0
      convertedList.get(45).dateTime == LocalDateTime.of(2013, 9, 26, 11, 15)
      convertedList.get(45).valuePerPeriod == 90.0
      convertedList.get(46).dateTime == LocalDateTime.of(2013, 9, 26, 11, 30)
      convertedList.get(46).valuePerPeriod == 75.0
      convertedList.get(47).dateTime == LocalDateTime.of(2013, 9, 26, 11, 45)
      convertedList.get(47).valuePerPeriod == 75.0
      convertedList.get(48).dateTime == LocalDateTime.of(2013, 9, 26, 12, 0)
      convertedList.get(48).valuePerPeriod == 0.0
      1470.0 == distributorTestValidation.totalItems(convertedList)


   }


}
