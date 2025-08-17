package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.util.TIntPair
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class AssignmentMinMaxToDistributionConverterTest extends Specification {

   def assignmentMinMaxToDistributionConverter = new AssignmentMinMaxToDistributionConverter()
   def dateTimeRange24
   def GeneratorParameters generatorParameters = Mock()


   def "AssignmentMinMaxToDistributionConverter for 8am to 10 pm"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 8, 0), LocalDateTime.of(2013, 9, 26, 20, 00))
      def staffValues = listOneDay3_4StaffValues()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == maxDistributionArray.size()
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      minDistributionArray[15].getValuePerPeriod() == 0
      maxDistributionArray[15].getValuePerPeriod() == 0
      minDistributionArray[16].getValuePerPeriod() == 3
      maxDistributionArray[16].getValuePerPeriod() == 4
      minDistributionArray[39].getValuePerPeriod() == 3
      maxDistributionArray[39].getValuePerPeriod() == 4
      minDistributionArray[40].getValuePerPeriod() == 3
      maxDistributionArray[40].getValuePerPeriod() == 4
   }


   def "AssignmentMinMaxToDistributionConverter for 4am to noon"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 4, 0), LocalDateTime.of(2013, 9, 26, 12, 00))
      def staffValues = listOneDay3_4StaffValues()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == maxDistributionArray.size()
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      minDistributionArray[7].getValuePerPeriod() == 0
      maxDistributionArray[7].getValuePerPeriod() == 0
      minDistributionArray[8].getValuePerPeriod() == 3
      maxDistributionArray[8].getValuePerPeriod() == 4
      minDistributionArray[23].getValuePerPeriod() == 3
      maxDistributionArray[23].getValuePerPeriod() == 4
      minDistributionArray[24].getValuePerPeriod() == 3
      maxDistributionArray[24I].getValuePerPeriod() == 4
   }


   def "AssignmentMinMaxToDistributionConverter for 11pm to 6 am"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 23, 0), LocalDateTime.of(2013, 9, 27, 6, 00))
      def staffValues = listTwoDay3_4StaffValues()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == maxDistributionArray.size()
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      minDistributionArray[45].getValuePerPeriod() == 0
      maxDistributionArray[45].getValuePerPeriod() == 0
      minDistributionArray[46].getValuePerPeriod() == 3
      maxDistributionArray[46].getValuePerPeriod() == 4
      minDistributionArray[59].getValuePerPeriod() == 3
      maxDistributionArray[59].getValuePerPeriod() == 4
      minDistributionArray[60].getValuePerPeriod() == 3
      maxDistributionArray[60].getValuePerPeriod() == 4
   }



   def "AssignmentMinMaxToDistributionConverter for two Days"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 8, 0), LocalDateTime.of(2013, 9, 27, 20, 00))
      def staffValues = listTwoDay3_4StaffValues()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == maxDistributionArray.size()
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      minDistributionArray[15].getValuePerPeriod() == 0
      maxDistributionArray[15].getValuePerPeriod() == 0
      minDistributionArray[16].getValuePerPeriod() == 3
      maxDistributionArray[16].getValuePerPeriod() == 4
      minDistributionArray[49].getValuePerPeriod() == 3
      maxDistributionArray[49].getValuePerPeriod() == 4
      minDistributionArray[61].getValuePerPeriod() == 3
      maxDistributionArray[61].getValuePerPeriod() == 4
      minDistributionArray[72].getValuePerPeriod() == 3
      maxDistributionArray[72].getValuePerPeriod() == 4
      minDistributionArray[87].getValuePerPeriod() == 3
      maxDistributionArray[87].getValuePerPeriod() == 4
      minDistributionArray[88].getValuePerPeriod() == 3
      maxDistributionArray[88].getValuePerPeriod() == 4

   }


   def "testing one day of Staff Values is converted to 30 minute distribution item lists"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 8, 0), LocalDateTime.of(2013, 9, 26, 20, 00))
      def staffValues = buildOneDayOfStaffValues()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      minDistributionArray.size() == maxDistributionArray.size()
      minDistributionArray.subList(0, 15).count { it.valuePerPeriod != 0 } == 0
      maxDistributionArray.subList(0, 15).count { it.valuePerPeriod != 0 } == 0
      minDistributionArray.subList(16, PlannerArraySizeConstants.ONEDAYSOF30).count { it.valuePerPeriod != 3 } == 0
      maxDistributionArray.subList(16, PlannerArraySizeConstants.ONEDAYSOF30).count { it.valuePerPeriod != 4 } == 0
      minDistributionArray.subList(PlannerArraySizeConstants.ONEDAYSOF30 + 1, PlannerArraySizeConstants.TWODAYSOF30).count { it.valuePerPeriod != 0 } == 0
      maxDistributionArray.subList(PlannerArraySizeConstants.ONEDAYSOF30 +1, PlannerArraySizeConstants.TWODAYSOF30).count { it.valuePerPeriod != 0 } == 0
   }


   def "testing one day of Staff Values is converted to 15 minute distribution item lists"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 8, 0), LocalDateTime.of(2013, 9, 26, 20, 00))
      def staffValues = buildOneDayOfStaffValues()
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_15)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF15
      minDistributionArray.size() == maxDistributionArray.size()

      minDistributionArray.subList(0, 31).count { it.valuePerPeriod != 0 } == 0
      maxDistributionArray.subList(0, 31).count { it.valuePerPeriod != 0 } == 0
      minDistributionArray.subList(32, PlannerArraySizeConstants.ONEDAYSOF15).count { it.valuePerPeriod < 1 } == 0
      maxDistributionArray.subList(32, PlannerArraySizeConstants.ONEDAYSOF15).count { it.valuePerPeriod < 1 } == 0
      minDistributionArray.subList(PlannerArraySizeConstants.ONEDAYSOF15 + 1, PlannerArraySizeConstants.TWODAYSOF15).count { it.valuePerPeriod != 0 } == 0
      maxDistributionArray.subList(PlannerArraySizeConstants.ONEDAYSOF15 + 1, PlannerArraySizeConstants.TWODAYSOF15).count { it.valuePerPeriod != 0 } == 0
   }

   def "testing two days of Staff Values is converted to 15 minute distribution item lists over midnight"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 23, 0), LocalDateTime.of(2013, 9, 27, 6, 00))
      def staffValues = buildOneDayOfStaffValues()
      staffValues.addAll(buildOneDayOfStaffValues())

      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_15)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF15
      minDistributionArray.size() == maxDistributionArray.size()

      minDistributionArray.subList(0, 91).count { it.valuePerPeriod != 0 } == 0
      maxDistributionArray.subList(0, 91).count { it.valuePerPeriod != 0 } == 0
      minDistributionArray.subList(92, PlannerArraySizeConstants.TWODAYSOF15).count { it.valuePerPeriod < 1 } == 0
      maxDistributionArray.subList(92, PlannerArraySizeConstants.TWODAYSOF15).count { it.valuePerPeriod < 1 } == 0
   }

   def "testing Staff Values is converted to 10 minute distribution item lists over midnight"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 23, 0), LocalDateTime.of(2013, 9, 27, 6, 00))
      def staffValues = buildOneDayOfStaffValues()
      staffValues.addAll(buildOneDayOfStaffValues())

      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_10)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF10
      minDistributionArray.size() == maxDistributionArray.size()

      minDistributionArray.subList(0, 137).count { it.valuePerPeriod != 0 } == 0
      maxDistributionArray.subList(0, 137).count { it.valuePerPeriod != 0 } == 0
      minDistributionArray.subList(138, PlannerArraySizeConstants.TWODAYSOF10).count { it.valuePerPeriod < 1 } == 0
      maxDistributionArray.subList(138, PlannerArraySizeConstants.TWODAYSOF10).count { it.valuePerPeriod < 1 } == 0
   }

   def "testing two day of Staff Values is converted to 30 minute distribution item lists covering midnight"() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 9, 26, 23, 0), LocalDateTime.of(2013, 9, 27, 7, 00))
      def staffValues = buildOneDayOfStaffValues()
      staffValues.addAll(buildOneDayOfStaffValues())

      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, PlannerArraySizeConstants.MINUTES_30)
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      when:
      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters)

      then:
      def minDistributionArray = assignmentMinMaxToDistributionConverter.getMinDistributionItemList()
      def maxDistributionArray = assignmentMinMaxToDistributionConverter.getMaxDistributionItemList();
      minDistributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      minDistributionArray.size() == maxDistributionArray.size()
      minDistributionArray.subList(0, 45).count { it.valuePerPeriod != 0 } == 0
      maxDistributionArray.subList(0, 45).count { it.valuePerPeriod != 0 } == 0
      minDistributionArray.subList(46, PlannerArraySizeConstants.TWODAYSOF30).count { it.valuePerPeriod != 3 } == 0
      maxDistributionArray.subList(46, PlannerArraySizeConstants.TWODAYSOF30).count { it.valuePerPeriod != 4 } == 0
   }


   def listOneDay3_4StaffValues() {
      def staffValues = []
      (1..288).each { staffValues.add(new TIntPair(3, 4)) }
      staffValues
   }


   def listTwoDay3_4StaffValues() {
      def staffValues = []
      (1..576).each { staffValues.add(new TIntPair(3, 4)) }
      staffValues
   }

   def buildOneDayOfStaffValues() {
      def oneDay = []
      (1..PlannerArraySizeConstants.ONEDAYSOF30).each { oneDay.addAll(buildBlockOfRandomValues()) }

      return oneDay
   }

   def buildBlockOfRandomValues() {
      def halfHour = []
      halfHour.add(new TIntPair(3, 4))
      halfHour.add(new TIntPair(4, 5))
      halfHour.add(new TIntPair(5, 6))
      halfHour.add(new TIntPair(6, 7))
      halfHour.add(new TIntPair(7, 8))
      halfHour.add(new TIntPair(8, 9))
      return halfHour
   }

}
