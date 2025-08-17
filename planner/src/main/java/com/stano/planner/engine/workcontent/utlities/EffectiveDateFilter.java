package com.stano.planner.engine.workcontent.utlities;

import com.unifocus.framework.daterange.ArbitraryDateRange;
import com.unifocus.framework.daterange.DateRange;
import java.time.LocalDate;

import com.stano.planner.engine.entities.AssignmentEffectiveDate;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.util.DateUtil;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class EffectiveDateFilter {

   public List<LocalDate> getEffectiveDates(PlannerSettings plannerSettings, DateRange dateRange) {

      List<LocalDate> effectiveDates = new ArrayList<LocalDate>();

      for (LocalDate date : dateRange) {

         for (AssignmentEffectiveDate assignmentEffectiveDate : plannerSettings.getEffectiveDates()) {

            DateRange effectiveDateRange = ArbitraryDateRange.of(assignmentEffectiveDate.getStartDate().withYear(date.getYear()),
                                                                 getEndDate(assignmentEffectiveDate.getEndDate(), date));

            if (effectiveDateRange.containsDate(date)) {
               effectiveDates.add(date);
            }
         }
      }

      return effectiveDates;
   }

   public boolean isEffective(PlannerSettings plannerSettings, LocalDate date) {
      return plannerSettings.getEffectiveDates()
                            .stream()
                            .anyMatch(eds -> ArbitraryDateRange.of(eds.getStartDate().withYear(date.getYear()),
                                                                   getEndDate(eds.getEndDate(), date))
                                                               .containsDate(date));
   }
   private LocalDate getEndDate(LocalDate assignmentEffectiveEndDate, LocalDate dateRangeDate) {
      LocalDate initialDate = assignmentEffectiveEndDate.withYear(dateRangeDate.getYear());
      return DateUtil.correctEndOfFebruary(initialDate.getMonthValue(), initialDate.getDayOfMonth(), initialDate.getYear());
   }
}
