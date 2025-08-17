package com.stano.planner.engine.workcontent

import com.stano.planner.engine.workcontent.salaried.SalaryCalculator
import com.stano.planner.engine.entities.SalariedStandard
import com.unifocus.framework.numbers.Numbers

import java.time.LocalDate
import spock.lang.Shared
import spock.lang.Specification

import static com.unifocus.framework.numbers.Numbers.roundRawHours
import static com.stano.planner.engine.entities.SalaryMode.MONTHLY
import static com.stano.planner.engine.entities.SalaryMode.WEEKLY

public class SalaryCalculatorTest extends Specification {

   static sunday = LocalDate.of(2013, 6, 16)
   static monday = LocalDate.of(2013, 6, 17)
   @Shared SalaryCalculator salaryCalculator = new SalaryCalculator();

   def "test calculate Monthly hours"() {

      def salariedStandard = new SalariedStandard()
      salariedStandard.setSalaryMode(MONTHLY)
      salariedStandard.setHoursPerYear(hoursPerYear)

      expect:
      hours == salaryCalculator.calculate(salariedStandard, localDate)

      where:
      localDate                  | hours   | hoursPerYear
      LocalDate.of(2013, 6, 17) | 5.78  | 2080.0
      LocalDate.of(2013, 6, 18) | 5.56  | 2000.0
      LocalDate.of(2013, 6, 19) | 2.89  | 1040.0
      LocalDate.of(2013, 6, 19) | 0.0     | 0.0
   }

   def "testing calculate weekly hours"() {

      def salariedStandard = new SalariedStandard()
      salariedStandard.setVacationHoursPerYear(vacationHours)
      salariedStandard.setHoursPerWeek(hoursPerWeek)
      salariedStandard.setHoursPerYear(hoursPerYear)
      salariedStandard.setSalaryMode(WEEKLY)

      expect:
      output == salaryCalculator.calculate(salariedStandard, localDate)

      where:
      hoursPerWeek | vacationHours | hoursPerYear | localDate | shiftHours | output
      0            | 0             | 2080.0       | monday    | 8          | 0.0
      40           | 0             | 2080         | monday    | 8          | 5.71
      41           | 0             | 2080         | monday    | 8          | 5.86
      40           | 0             | 2080         | sunday    | 8          | 5.74
      40           | 40            | 2080         | monday    | 8          | 5.60
      40           | 40            | 2080         | sunday    | 8          | 5.63
      null         | 0             | 2080.0       | monday    | 8          | 0.0
      40           | null          | 2080         | sunday    | 8          | 5.74
      null         | null          | 2080         | sunday    | 8          | 0.0
   }

   def "weekly hours for non-sunday days * 6 + sunday days should equal hours per week" () {

      def standards = (1..80).collect { hours ->
         new SalariedStandard(vacationHoursPerYear: 0,
                              hoursPerWeek: hours,
                              hoursPerYear: hours * 52,
                              salaryMode: WEEKLY)
      }

      expect:
      standards.each {
         assertComputedHoursEqualsTotalWeeklyHours(it)
      }
   }

   def assertComputedHoursEqualsTotalWeeklyHours(SalariedStandard salariedStandard) {
      def notSundayHours = salaryCalculator.calculate(salariedStandard, LocalDate.of(2013, 6, 18))
      def sundayHours = salaryCalculator.calculate(salariedStandard, LocalDate.of(2013, 6, 16))

      assert roundRawHours((notSundayHours * 6) + sundayHours) == salariedStandard.getHoursPerWeek()
   }

   def "test number of days per month"() {

      expect:
      output == salaryCalculator.getNumberOfDaysInMonth(input)

      where:
      input                       | output
      LocalDate.of(2013, 6, 17)  | 30
      LocalDate.of(2012, 2, 17)  | 29
      LocalDate.of(2011, 2, 17)  | 28
      LocalDate.of(2013, 8, 26)  | 31
      LocalDate.of(2012, 12, 25) | 31
      LocalDate.of(2012, 5, 17)  | 31
   }
}
