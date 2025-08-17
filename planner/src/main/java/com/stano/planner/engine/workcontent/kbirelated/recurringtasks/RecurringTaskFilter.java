package com.stano.planner.engine.workcontent.kbirelated.recurringtasks;

import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.RecurringTaskStandard;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class RecurringTaskFilter {
   public static List<RecurringTaskStandard> filterForShiftAndDateAndStandardSet(AssignmentShift shift, LocalDate date, int standardSetId) {
      List<RecurringTaskStandard> standards = new ArrayList<>();

      for (RecurringTaskStandard standard : shift.getAssignment().getRecurringTaskStandards()) {
         if (standard.getOccursDuringShift() == shift &&
             standard.isApplicableToDate(date) &&
             standard.getStandardSet().getId() == standardSetId ) {
            standards.add(standard);
         }
      }
      return standards;
   }
   private RecurringTaskFilter() {}
}
