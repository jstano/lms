package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.entities.AssignmentEffectiveDate
import com.stano.planner.engine.entities.PlannerSettings
import com.unifocus.framework.daterange.ArbitraryDateRange
import spock.lang.Specification

import java.time.LocalDate

public class EffectiveDateFilterTest extends Specification {

   void testEffectiveDateFilter() {

      def dateRange = ArbitraryDateRange.of(LocalDate.of(2012, 12, 25), LocalDate.of(2013, 1, 7))

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getEffectiveDates() >> assignmentEffectiveDates

      def effectiveDateFilter = new EffectiveDateFilter()

      when:
      def filteredDateList = effectiveDateFilter.getEffectiveDates(plannerSettings, dateRange)

      then:
      filteredDateList.size() == numberOfDates

      where:
      numberOfDates | assignmentEffectiveDates
      14            | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 1), endDate: LocalDate.of(2000, 12, 31))]
      6             | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 12, 29), endDate: LocalDate.of(2000, 12, 31)),
                       new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 1), endDate: LocalDate.of(2000, 1, 3))]
      8             | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 12, 1), endDate: LocalDate.of(2000, 12, 29)),
                       new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 5), endDate: LocalDate.of(2000, 2, 3))]
      0             | []
      0             | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 2, 1), endDate: LocalDate.of(2000, 11, 30))]
   }

   def "if end date of effective range is Feb 28th, bump to Feb 29th on leap years"() {
      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getEffectiveDates() >> [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 2, 1), endDate: LocalDate.of(2000, 2, 28))]

      def effectiveDateFilter = new EffectiveDateFilter()

      when:
      def filteredDateList = effectiveDateFilter.getEffectiveDates(plannerSettings, dateRange)

      then:
      filteredDateList.size() == effectiveDates.size()
      filteredDateList.containsAll(effectiveDates)

      where:
      dateRange                                              | effectiveDates
      ArbitraryDateRange.of(ld(2019, 2, 25), ld(2019, 3, 2)) | [ld(2019, 2, 25), ld(2019, 2, 26), ld(2019, 2, 27), ld(2019, 2, 28)]
      ArbitraryDateRange.of(ld(2020, 2, 25), ld(2020, 3, 2)) | [ld(2020, 2, 25), ld(2020, 2, 26), ld(2020, 2, 27), ld(2020, 2, 28), ld(2020, 2, 29)]
      ArbitraryDateRange.of(ld(2021, 2, 25), ld(2021, 3, 2)) | [ld(2021, 2, 25), ld(2021, 2, 26), ld(2021, 2, 27), ld(2021, 2, 28)]

   }

   def "check to see if date is effective for assignment"() {
      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getEffectiveDates() >> assignmentEffectiveDates
      def effectiveDateFilter = new EffectiveDateFilter()

      expect:
      expectedResult == effectiveDateFilter.isEffective(plannerSettings, date)

      where:
      date            | assignmentEffectiveDates                                                                                  | expectedResult
      ld(2020, 3, 31) | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 1), endDate: LocalDate.of(2000, 3, 31)),
                         new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 4, 2), endDate: LocalDate.of(2000, 12, 31))] | true
      ld(2020, 4, 1)  | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 1), endDate: LocalDate.of(2000, 3, 31)),
                         new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 4, 2), endDate: LocalDate.of(2000, 12, 31))] | false
      ld(2020, 4, 2)  | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 1), endDate: LocalDate.of(2000, 3, 31)),
                         new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 4, 2), endDate: LocalDate.of(2000, 12, 31))] | true
      ld(2019, 2, 28) | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 1), endDate: LocalDate.of(2000, 2, 28))]  | true
      ld(2020, 2, 29) | [new AssignmentEffectiveDate(startDate: LocalDate.of(2000, 1, 1), endDate: LocalDate.of(2000, 2, 28))] | true
   }
}
