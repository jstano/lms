package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.SpreadValuesArrayCreator
import spock.lang.Specification

public class SpreadValuesArrayCreatorTest extends Specification {

   def SpreadValuesArrayCreator spreadValuesArrayCreator


   def setup() {
      spreadValuesArrayCreator = new SpreadValuesArrayCreator()
   }


   def "build a list of spread standard values that are stored in 5 minute increments"() {
      def arrayMidnightTo7am = spreadValuesArrayCreator.buildListIncrementsOf5(84, 0)
      def sevenAMTo730 = spreadValuesArrayCreator.buildListIncrementsOf5(6, 3)
      def array730To830 = spreadValuesArrayCreator.buildListIncrementsOf5(12, 4)
      def array830To10 = spreadValuesArrayCreator.buildListIncrementsOf5(18, 5)
      def array10To1130 = spreadValuesArrayCreator.buildListIncrementsOf5(18, 6)
      def array1130ToNoon = spreadValuesArrayCreator.buildListIncrementsOf5(6, 5)
      def arrayNoonToMidnight = spreadValuesArrayCreator.buildListIncrementsOf5(144, 0)

      when:
      def allDay = arrayMidnightTo7am + sevenAMTo730 + array730To830 + array830To10 + array10To1130 + array1130ToNoon + arrayNoonToMidnight

      then:
      allDay.size() == 288
   }


   def "build a list of spread standard values that are stored in 10 minute increments"() {
      def arrayMidnightTo7am = spreadValuesArrayCreator.buildListIncrementsOf10(42, 0)
      def sevenAMTo730 = spreadValuesArrayCreator.buildListIncrementsOf10(3, 3)
      def array730To830 = spreadValuesArrayCreator.buildListIncrementsOf10(6, 4)
      def array830To10 = spreadValuesArrayCreator.buildListIncrementsOf10(9, 5)
      def array10To1130 = spreadValuesArrayCreator.buildListIncrementsOf10(9, 6)
      def array1130ToNoon = spreadValuesArrayCreator.buildListIncrementsOf10(3, 5)
      def arrayNoonToMidnight = spreadValuesArrayCreator.buildListIncrementsOf10(72, 0)

      when:
      def allDay = arrayMidnightTo7am + sevenAMTo730 + array730To830 + array830To10 + array10To1130 + array1130ToNoon + arrayNoonToMidnight

      then:
      allDay.size() == 144
   }

   def "build a list of spread standard values that are stored in 15 minute increments"() {
      def arrayMidnightTo7am = spreadValuesArrayCreator.buildListIncrementsOf10(28, 0)
      def sevenAMTo730 = spreadValuesArrayCreator.buildListIncrementsOf10(2, 3)
      def array730To830 = spreadValuesArrayCreator.buildListIncrementsOf10(4, 4)
      def array830To10 = spreadValuesArrayCreator.buildListIncrementsOf10(6, 5)
      def array10To1130 = spreadValuesArrayCreator.buildListIncrementsOf10(6, 6)
      def array1130ToNoon = spreadValuesArrayCreator.buildListIncrementsOf10(2, 5)
      def arrayNoonToMidnight = spreadValuesArrayCreator.buildListIncrementsOf10(48, 0)

      when:
      def allDay = arrayMidnightTo7am + sevenAMTo730 + array730To830 + array830To10 + array10To1130 + array1130ToNoon + arrayNoonToMidnight

      then:
      allDay.size() == 96
   }

   def "build a list of spread standard values that are stored in 30 minute increments"() {
      def arrayMidnightTo7am = spreadValuesArrayCreator.buildListIncrementsOf30(14, 0)
      def sevenAMTo730 = spreadValuesArrayCreator.buildListIncrementsOf30(1, 3)
      def array730To830 = spreadValuesArrayCreator.buildListIncrementsOf30(2, 4)
      def array830To10 = spreadValuesArrayCreator.buildListIncrementsOf30(3, 5)
      def array10To1130 = spreadValuesArrayCreator.buildListIncrementsOf30(3, 6)
      def array1130ToNoon = spreadValuesArrayCreator.buildListIncrementsOf30(1, 5)
      def arrayNoonToMidnight = spreadValuesArrayCreator.buildListIncrementsOf30(24, 0)

      when:
      def allDay = arrayMidnightTo7am + sevenAMTo730 + array730To830 + array830To10 + array10To1130 + array1130ToNoon + arrayNoonToMidnight

      then:
      allDay.size() == 48
   }


}
