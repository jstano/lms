package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.InheritedPlannerSettings
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.utlities.ArrayHelper
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.util.TimeUtil
import com.unifocus.framework.datetimerange.DateTimeRange
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

public class DistributionItemTrackerTest extends Specification {

   def arrayHelper = new ArrayHelper()
   def bodyCountList

   def setup() {
      def dateTimeRange = new DateTimeRange(ldt(2013, 8, 26, 7, 30), ldt(2013, 8, 26, 12, 0))
      bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
   }

   def "testing private constructor for code coverage"() {
      when:
      def contentTrackerUtility = new DistributionItemTracker();

      then: contentTrackerUtility != null
   }

   def "test findFirstNonZeroDistributionItem with empty bodiesperperiod should return null"() {

      def generatorParameters = Mock(GeneratorParameters)

      when:
      def bean = DistributionItemTracker.findFirstNonZeroDistributionItem([], generatorParameters)

      then:
      bean == null
   }

   def "testing that the findFirst() will return the first nonzero distribution item"() {

      arrayHelper.populateTestArray(array, startingIndex, bodyCountList)

      GeneratorParameters generatorParameters = Mock()
      PlannerSettings plannerSettings = Mock()
      AssignmentShift assignmentShift = Mock()
      AssignmentShiftDetail assignmentShiftDetail = Mock()

      generatorParameters.getShiftDate() >> startDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> 30
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()

      when:
      def bean = DistributionItemTracker.findFirstNonZeroDistributionItem(bodyCountList, generatorParameters)

      then:
      bean.startDateTime == startDateTime

      where:
      startingIndex | array           | startDateTime
      15            | example1Array() | ldt(2013, 8, 26, 7, 30)
      20            | example2Array() | ldt(2013, 8, 26, 10, 30)
   }

   def "testing that the findFirst() will return a null if no values > 0 are found"() {
      arrayHelper.populateTestArray([], 15, bodyCountList)

      GeneratorParameters generatorParameters = Mock()
      PlannerSettings plannerSettings = Mock()
      AssignmentShift assignmentShift = Mock()
      AssignmentShiftDetail assignmentShiftDetail = Mock()

      def shiftStartDateTime = LocalDateTime.of(2013, 8, 26, 8, 0)

      generatorParameters.getShiftDate() >> shiftStartDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> 30
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      assignmentShiftDetail.getStartTime() >> shiftStartDateTime.toLocalTime()

      when:
      def bean = DistributionItemTracker.findFirstNonZeroDistributionItem(bodyCountList, generatorParameters)

      then:
      bean == null
   }

   def "test find end"() {
      arrayHelper.populateTestArray(array, startingIndex, bodyCountList)

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> 30

      def assignmentShiftDetail = Mock(AssignmentShiftDetail)
      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> startDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      def bean = DistributionItemTracker.findFirstNonZeroDistributionItem(bodyCountList, generatorParameters)

      when:
      DistributionItemTracker.findWorkContentEndpoint(bean, bodyCountList, generatorParameters)

      then:
      bean.endDateTime == endDateTime

      where:
      startingIndex | array                | startDateTime            | endDateTime
      15            | example1Array()      | ldt(2013, 8, 26, 7, 30)  | ldt(2013, 8, 26, 12, 0)
      20            | example2Array()      | ldt(2013, 8, 26, 10, 30) | ldt(2013, 8, 26, 14, 30)
      15            | getArrayOfOneAt8am() | ldt(2013, 8, 26, 8, 0)   | ldt(2013, 8, 26, 8, 30)
   }

   def "test find minimum"() {
      arrayHelper.populateTestArray(array, startingIndex, bodyCountList)

      GeneratorParameters generatorParameters = Mock()
      PlannerSettings plannerSettings = Mock()
      AssignmentShift assignmentShift = Mock()
      AssignmentShiftDetail assignmentShiftDetail = Mock()

      generatorParameters.getShiftDate() >> startDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> 30
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      plannerSettings.getMinShift() >> 4
      plannerSettings.getMaxShift() >> 8

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()

      def bean = DistributionItemTracker.findFirstNonZeroDistributionItem(bodyCountList, generatorParameters)
      DistributionItemTracker.findWorkContentEndpoint(bean, bodyCountList, generatorParameters)

      when:
      DistributionItemTracker.findMinimumValueInRange(bean, bodyCountList)

      then:
      bean.startDateTime == startDateTime
      bean.endDateTime == endDateTime
      bean.minValue == minValue

      where:
      startingIndex | array           | minValue | startDateTime            | endDateTime
      15            | example1Array() | 1        | ldt(2013, 8, 26, 7, 30)  | ldt(2013, 8, 26, 12, 0)
      15            | example3Array() | 3        | ldt(2013, 8, 26, 7, 30)  | ldt(2013, 8, 26, 12, 0)
      20            | example2Array() | 1        | ldt(2013, 8, 26, 10, 30) | ldt(2013, 8, 26, 14, 30)
   }

   def "testing the deduction of a minimum value from each item in an array"() {

      arrayHelper.populateTestArray(array, startingIndex, bodyCountList)

      GeneratorParameters generatorParameters = Mock()
      PlannerSettings plannerSettings = Mock()
      AssignmentShift assignmentShift = Mock()
      AssignmentShiftDetail assignmentShiftDetail = Mock()

      generatorParameters.getShiftDate() >> startDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> 30
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()


      def bean = DistributionItemTracker.findFirstNonZeroDistributionItem(bodyCountList, generatorParameters)
      DistributionItemTracker.findWorkContentEndpoint(bean, bodyCountList, generatorParameters)
      DistributionItemTracker.findMinimumValueInRange(bean, bodyCountList)

      when:
      DistributionItemTracker.deductMinimumValueFromListItems(bodyCountList, bean)

      then:
      bodyCountList.get(15).valuePerPeriod == getArrayAfterDeductions().get(0) - minValue
      bodyCountList.get(16).valuePerPeriod == getArrayAfterDeductions().get(1) - minValue
      bodyCountList.get(17).valuePerPeriod == getArrayAfterDeductions().get(2) - minValue
      bodyCountList.get(18).valuePerPeriod == getArrayAfterDeductions().get(3) - minValue
      bodyCountList.get(19).valuePerPeriod == getArrayAfterDeductions().get(4) - minValue
      bodyCountList.get(20).valuePerPeriod == getArrayAfterDeductions().get(5) - minValue
      bodyCountList.get(21).valuePerPeriod == getArrayAfterDeductions().get(6) - minValue
      bodyCountList.get(22).valuePerPeriod == getArrayAfterDeductions().get(7) - minValue
      bodyCountList.get(23).valuePerPeriod == getArrayAfterDeductions().get(8) - minValue


      where:
      startingIndex | array                     | minValue | startDateTime           | endDateTime
      15            | getArrayAfterDeductions() | 3        | ldt(2013, 8, 26, 7, 30) | ldt(2013, 8, 26, 11, 30)
   }

   def "testing findLastNonZeroDistributionItemWithMinMaxShift for PlannedShifts"() {

      arrayHelper.populateTestArray(array, startIndex, bodyCountList)
      def periodLength = 30

      GeneratorParameters generatorParameters = Mock()
      PlannerSettings plannerSettings = Mock()
      AssignmentShift assignmentShift = Mock()
      AssignmentShiftDetail assignmentShiftDetail = Mock()

      generatorParameters.getShiftDate() >> shiftSDT.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> periodLength
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail
      generatorParameters.getPeriodsPerDay() >> 48

      assignmentShiftDetail.getStartTime() >> shiftSDT.toLocalTime()
      assignmentShiftDetail.getEndTime() >> endDateTime.toLocalTime()

      plannerSettings.getMinShift() >> minShift
      plannerSettings.getMaxShift() >> maxShift

      WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)
      workContentTrackerBean.setStartDateTime(startDateTime)

      when:
      DistributionItemTracker.findPlannedShiftEndpoint(workContentTrackerBean, generatorParameters, bodyCountList)

      then:
      workContentTrackerBean.getEndingIndex() == endingIndex

      where:
      minShift | maxShift | startIndex | endingIndex | array           | startDateTime           | endDateTime             | shiftSDT
      4.0      | 8.0      | 16         | 25          | example1Array() | ldt(2013, 8, 26, 8, 0)  | ldt(2013, 8, 26, 16, 0) | ldt(2013, 8, 26, 8, 0)
      4.0      | 8.0      | 46         | 55          | example1Array() | ldt(2013, 8, 26, 23, 0) | ldt(2013, 8, 27, 4, 0)  | ldt(2013, 8, 26, 23, 0)
      4.0      | 8.0      | 16         | 25          | example3Array() | ldt(2013, 8, 26, 8, 0)  | ldt(2013, 8, 26, 16, 0) | ldt(2013, 8, 26, 8, 0)
      4.0      | 8.0      | 46         | 55          | example3Array() | ldt(2013, 8, 26, 23, 0) | ldt(2013, 8, 27, 4, 0)  | ldt(2013, 8, 26, 23, 0)
      0.0      | 0.0      | 16         | 16          | example1Array() | ldt(2013, 8, 26, 8, 0)  | ldt(2013, 8, 26, 16, 0) | ldt(2013, 8, 26, 8, 0)
      4.0      | 8.0      | 46         | 55          | example4Array() | ldt(2013, 8, 27, 0, 0)  | ldt(2013, 8, 27, 4, 0)  | ldt(2013, 8, 26, 23, 0)
   }

   def "test findPlannedLongShiftEndpoint"() {
      PlannerSettings plannerSettings = new InheritedPlannerSettings(periodLength: 30, minShift: 4.0, maxShift: 8.0)
      AssignmentShiftDetail assignmentShiftDetail = new AssignmentShiftDetail(startTime: startDateTime.toLocalTime(), endTime: endDateTime.toLocalTime())

      GeneratorParameters generatorParameters = new GeneratorParameters(new PlannerModel(), new Assignment(), plannerSettings, startDateTime.toLocalDate(), assignmentShiftDetail)

      arrayHelper.populateTestArray(array, startingIndex, bodyCountList)

      WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)
      workContentTrackerBean.setStartDateTime(startDateTime)

      when:
      DistributionItemTracker.findPlannedLongShiftEndpoint(workContentTrackerBean, generatorParameters, bodyCountList)

      then:
      workContentTrackerBean.endingIndex == endingIndex

      where:
      startingIndex | endingIndex | array           | startDateTime           | endDateTime
      16            | 25          | example1Array() | ldt(2013, 8, 26, 8, 0)  | ldt(2013, 8, 26, 16, 0)
      46            | 55          | example1Array() | ldt(2013, 8, 26, 23, 0) | ldt(2013, 8, 27, 4, 0)
      16            | 25          | example3Array() | ldt(2013, 8, 26, 8, 0)  | ldt(2013, 8, 26, 16, 0)
      46            | 55          | example3Array() | ldt(2013, 8, 26, 23, 0) | ldt(2013, 8, 27, 4, 0)
   }

   def "test findPlannedLongShiftEndpoint with index limits"() {
      LocalDateTime testStart = LocalDateTime.of(2024, 12, 6, 6, 30, 0)
      LocalDateTime testEnd = LocalDateTime.of(2024, 12, 6, 22, 0, 0)
      PlannerSettings plannerSettings = new InheritedPlannerSettings(periodLength: 15, minShift: 4.0, maxShift: 8.0)
      AssignmentShiftDetail assignmentShiftDetail = new AssignmentShiftDetail(startTime: testStart.toLocalTime(), endTime: testEnd.toLocalTime())

      GeneratorParameters generatorParameters = new GeneratorParameters(new PlannerModel(), new Assignment(), plannerSettings, testStart.toLocalDate(), assignmentShiftDetail)

      def dateTimeRange = new DateTimeRange(ldt(2024, 12, 6, 6, 30), ldt(2024, 12, 7, 22, 0))
      List<DistributionItem> bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 15)

      LocalDateTime endOfBodiesDT = LocalDateTime.of(2024, 12, 7, 23, 15)
      WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)
      workContentTrackerBean.setStartDateTime(LocalDateTime.of(2024, 12, 7, 23, 15))

      when:
      DistributionItemTracker.findPlannedLongShiftEndpoint(workContentTrackerBean, generatorParameters, bodyCountList)

      then:
      workContentTrackerBean.endDateTime != endOfBodiesDT
   }

   def "test findPlannedLongShiftEndpoint period length 15 and endpoint outside periods"() {
      PlannerSettings plannerSettings = new InheritedPlannerSettings(periodLength: 15, minShift: 4.0, maxShift: 8.0)
      LocalDate shiftDate = LocalDate.of(2023, 12, 9)
      AssignmentShiftDetail assignmentShiftDetail = new AssignmentShiftDetail(startTime: LocalTime.of(6, 30, 00), endTime: LocalTime.of(22, 00, 00))

      GeneratorParameters generatorParameters = new GeneratorParameters(new PlannerModel(), new Assignment(), plannerSettings, shiftDate, assignmentShiftDetail)

      DateTimeRange dateTimeRange = new DateTimeRange(ldt(2023, 12, 9, 0, 0), ldt(2023, 12, 9, 23, 45))
      List<DistributionItem> bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 15)
      bodyCountList.forEach({ it -> it.setValuePerPeriod(1) })

      WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)
      workContentTrackerBean.setStartDateTime(ldt(2023, 12, 10, 22, 30))

      when:
      DistributionItemTracker.findPlannedLongShiftEndpoint(workContentTrackerBean, generatorParameters, bodyCountList)

      then:
      workContentTrackerBean.startDateTime.getYear() == 2023
      workContentTrackerBean.startDateTime.getMonthOfYear() == 12
      workContentTrackerBean.startDateTime.getDayOfMonth() == 10
      workContentTrackerBean.startDateTime.getHourOfDay() == 22
      workContentTrackerBean.startDateTime.getMinuteOfHour() == 30

      workContentTrackerBean.endDateTime.getYear() == 2023
      workContentTrackerBean.endDateTime.getMonthOfYear() == 12
      workContentTrackerBean.endDateTime.getDayOfMonth() == 10
      workContentTrackerBean.endDateTime.getHourOfDay() == 23
      workContentTrackerBean.endDateTime.getMinuteOfHour() == 45

      workContentTrackerBean.periodsPerDay == 96
      workContentTrackerBean.minValue == 0
      workContentTrackerBean.startingIndex == 186
      workContentTrackerBean.endingIndex == 191
   }

   def "test adjusting for minShift"() {
      arrayHelper.populateTestArray(array, 16, bodyCountList)
      int periodLength = 30

      GeneratorParameters generatorParameters = Mock()
      PlannerSettings plannerSettings = Mock()
      AssignmentShift assignmentShift = Mock()
      AssignmentShiftDetail assignmentShiftDetail = Mock()

      generatorParameters.getShiftDate() >> startDateTime.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> periodLength
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      plannerSettings.getMinShift() >> minShiftLength
      plannerSettings.getMaxShift() >> maxShiftLength

      assignmentShiftDetail.getStartTime() >> startDateTime.toLocalTime()

      WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)
      workContentTrackerBean.setStartDateTime(startDateTime)
      workContentTrackerBean.setEndDateTime(endDateTime)

      when:
      DistributionItemTracker.adjustForMinShift(workContentTrackerBean, endDateTime, generatorParameters)

      then:
      workContentTrackerBean.getEndingIndex() == endingIndex

      where:
      endingIndex | array           | startDateTime          | endDateTime             | minShiftLength | maxShiftLength
      32          | [1, 1, 1, 1, 1] | ldt(2013, 8, 26, 8, 0) | ldt(2013, 8, 26, 16, 0) | 4              | 8
      22          | example1Array() | ldt(2013, 8, 26, 8, 0) | ldt(2013, 8, 26, 11, 0) | 4              | 8
      32          | [1, 1, 1, 1, 1] | ldt(2013, 8, 26, 8, 0) | ldt(2013, 8, 26, 16, 0) | 8              | 8
      22          | example1Array() | ldt(2013, 8, 26, 8, 0) | ldt(2013, 8, 26, 11, 0) | 8              | 10
   }

   void testAdjustForMinShift() {

      def periodLength = 30

      GeneratorParameters generatorParameters = Mock()
      PlannerSettings plannerSettings = Mock()
      AssignmentShift assignmentShift = Mock()
      AssignmentShiftDetail assignmentShiftDetail = Mock()

      generatorParameters.getShiftDate() >> shiftStartDT.toLocalDate()
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getPlannerSettings().getPeriodLength() >> periodLength
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail
      generatorParameters.getPeriodsPerDay() >> 48

      plannerSettings.getMinShift() >> minShift
      plannerSettings.getMaxShift() >> 8.0

      assignmentShiftDetail.getStartTime() >> workStartDT.toLocalTime()
      assignmentShiftDetail.getShiftLength() >> TimeUtil.durationInFractionalHours(shiftStartDT, shiftEndDT);

      def WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)

      workContentTrackerBean.startDateTime = workStartDT
      workContentTrackerBean.endDateTime = workEndDT

      when:
      DistributionItemTracker.adjustForMinShift(workContentTrackerBean, shiftEndDT, generatorParameters)

      then:
      workContentTrackerBean.startingIndex == startingIndex
      workContentTrackerBean.endingIndex == endingIndex


      where:
      minShift | workStartDT             | workEndDT               | shiftStartDT           | shiftEndDT             | startingIndex | endingIndex
      8.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 10, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32
      8.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 12, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32
      8.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 14, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32
      8.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 16, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32

      8.0      | ldt(2013, 1, 1, 10, 0)  | ldt(2013, 1, 1, 12, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32
      8.0      | ldt(2013, 1, 1, 10, 0)  | ldt(2013, 1, 1, 14, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32
      8.0      | ldt(2013, 1, 1, 10, 0)  | ldt(2013, 1, 1, 16, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32

      4.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 10, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 24
      4.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 12, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 24
      4.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 14, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 28
      4.0      | ldt(2013, 1, 1, 8, 0)   | ldt(2013, 1, 1, 16, 0)  | ldt(2013, 1, 1, 8, 0)  | ldt(2013, 1, 1, 16, 0) | 16            | 32

      4.0      | ldt(2013, 1, 1, 14, 0)  | ldt(2013, 1, 1, 16, 0)  | ldt(2013, 1, 1, 11, 0) | ldt(2013, 1, 1, 16, 0) | 24            | 32
      4.0      | ldt(2013, 1, 1, 13, 0)  | ldt(2013, 1, 1, 15, 0)  | ldt(2013, 1, 1, 11, 0) | ldt(2013, 1, 1, 16, 0) | 24            | 32
      4.0      | ldt(2013, 1, 1, 12, 0)  | ldt(2013, 1, 1, 14, 0)  | ldt(2013, 1, 1, 11, 0) | ldt(2013, 1, 1, 16, 0) | 24            | 32
      4.0      | ldt(2013, 1, 1, 11, 0)  | ldt(2013, 1, 1, 13, 0)  | ldt(2013, 1, 1, 11, 0) | ldt(2013, 1, 1, 16, 0) | 22            | 30

      8.0      | ldt(2013, 1, 1, 22, 0)  | ldt(2013, 1, 2, 0, 0)   | ldt(2013, 1, 1, 22, 0) | ldt(2013, 1, 2, 6, 0)  | 44            | 60

      16.0     | ldt(2013, 1, 1, 21, 30) | ldt(2013, 1, 1, 22, 30) | ldt(2013, 1, 1, 22, 0) | ldt(2013, 1, 2, 4, 0)  | 43            | 55
      16.0     | ldt(2013, 1, 2, 2, 0)   | ldt(2013, 1, 2, 4, 30)  | ldt(2013, 1, 1, 22, 0) | ldt(2013, 1, 2, 4, 0)  | 45            | 57
      16.0     | ldt(2013, 1, 1, 21, 30) | ldt(2013, 1, 2, 4, 30)  | ldt(2013, 1, 1, 22, 0) | ldt(2013, 1, 2, 4, 0)  | 43            | 57

   }

   def example1Array() {
      return [1, 2, 1, 3, 4, 4, 3, 2, 1]
   }

   def example2Array() {
      return [0, 2, 1, 3, 4, 4, 3, 2, 1]
   }

   def example3Array() {
      return [6, 7, 8, 9, 10, 3, 9, 8, 7]
   }

   def example4Array() {
      return [0, 0, 8, 9, 10, 3, 9, 8, 7]
   }

   def getArrayAfterDeductions() {
      return [6, 7, 8, 9, 10, 3, 9, 8, 7]
   }

   def getArrayOfOneAt8am() {
      return [0, 1, 0, 0, 0, 0, 0, 0, 0]
   }

   def ldt(year, month, day, hour, minute) {

      LocalDateTime.of(year, month, day, hour, minute)
   }
}
