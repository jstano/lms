package com.stano.planner.engine.workcontent.salaried;

import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.numbers.Numbers;
import com.stano.planner.engine.entities.SalariedStandard;

import java.time.DayOfWeek;
import java.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class SalaryCalculator {
   private static final int DAYS_PER_LEAP_YEAR = 366;
   private static final int DAYS_PER_YEAR = 365;
   private static final int MONTHS_PER_YEAR = 12;

   public double calculate(SalariedStandard salariedStandard, LocalDate localDate) {
      switch (salariedStandard.getSalaryMode()) {
         case MONTHLY:
            return calculateMonthlyHours(salariedStandard, localDate);
         case WEEKLY:
            return calculateWeeklyHours(salariedStandard, localDate);
         default:
            return 0.0;
      }
   }

   private double calculateMonthlyHours(SalariedStandard salariedStandard, LocalDate localDate) {
      double hoursPerYear = salariedStandard.getHoursPerYear() == null ? 0.0 : salariedStandard.getHoursPerYear();
      return Numbers.roundHours(hoursPerYear / MONTHS_PER_YEAR / getNumberOfDaysInMonth(localDate));
   }

   private int getNumberOfDaysInMonth(LocalDate localDate) {
      return localDate.lengthOfMonth();
   }

   private double calculateWeeklyHours(SalariedStandard salariedStandard, LocalDate localDate) {
      int numberNotSundayDays = DateTimeConstants.DAYS_PER_WEEK - 1;
      int daysPerYear = localDate.isLeapYear() ? DAYS_PER_LEAP_YEAR : DAYS_PER_YEAR;
      int weeksPerYear = daysPerYear / DateTimeConstants.DAYS_PER_WEEK;
      double vacationHoursPerYear = getVacationHours(salariedStandard);

      double stdHoursPerWeek = getStdHoursPerWeek(salariedStandard);
      double hoursPerYear = (stdHoursPerWeek * weeksPerYear) - vacationHoursPerYear;
      double adjHoursPerWeek = hoursPerYear / weeksPerYear;

      double monSatHours = Numbers.roundHours(hoursPerYear / weeksPerYear / DateTimeConstants.DAYS_PER_WEEK);
      double sunHours = Numbers.roundHours(adjHoursPerWeek - (monSatHours * numberNotSundayDays));

      return localDate.getDayOfWeek() == DayOfWeek.SUNDAY ? sunHours : monSatHours;
   }

   private double getVacationHours(SalariedStandard salariedStandard) {
      return salariedStandard.getVacationHoursPerYear() == null ? 0.0 : salariedStandard.getVacationHoursPerYear();
   }

   private double getStdHoursPerWeek(SalariedStandard salariedStandard) {
      return salariedStandard.getHoursPerWeek() == null ? 0.0 : salariedStandard.getHoursPerWeek();
   }
}
