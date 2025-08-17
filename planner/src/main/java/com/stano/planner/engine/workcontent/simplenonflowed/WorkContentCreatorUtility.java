package com.stano.planner.engine.workcontent.simplenonflowed;

import com.unifocus.framework.datetimerange.DateTimeRange;
import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.WorkContent;
import com.stano.planner.engine.entities.WorkContentType;

import java.time.LocalDate;
import java.time.LocalDateTime;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class WorkContentCreatorUtility {

   private WorkContentCreatorUtility() {

   }
   // Fixed work means All start times are identical, all end times are identical, hours value is exact match to shift duration.
   public static Collection<WorkContent> createFixedWorkContentRecord(List<PlanType> planTypes,
                                                                      Assignment assignment,
                                                                      LocalDate shiftDate,
                                                                      DateTimeRange shiftRange) {
      double hours = shiftRange.getFractionalHours();
      return createWorkContentRecord(planTypes,
                                     assignment,
                                     shiftDate,
                                     shiftRange.getStartDateTime(),
                                     shiftRange.getStartDateTime(),
                                     shiftRange.getEndDateTime(),
                                     shiftRange.getStartDateTime(),
                                     shiftRange.getEndDateTime(),
                                     hours);
   }

   public static Collection<WorkContent> createWorkContentRecord(List<PlanType> planTypes,
                                                                 Assignment assignment,
                                                                 LocalDate shiftDate,
                                                                 LocalDateTime earliestStartDateTime,
                                                                 LocalDateTime latestStartDateTime,
                                                                 LocalDateTime latestEndDateTime,
                                                                 LocalDateTime calculatedStartDateTime,
                                                                 LocalDateTime calculatedEndDateTime,
                                                                 Double calculatedHours) {

      List<WorkContent> workContents = new ArrayList<>();

      for (PlanType planType : planTypes) {
         WorkContent workContent = new WorkContent();
         workContent.setAssignmentAndJob(assignment);
         workContent.setShiftType(planType);
         workContent.setWorkContentType(WorkContentType.NON_EVENT_RELATED);
         workContent.setShiftDate(shiftDate);
         workContent.setEarliestStartDateTime(earliestStartDateTime);
         workContent.setPreferredStartDateTime(latestStartDateTime);
         workContent.setLatestEndDateTime(latestEndDateTime);
         workContent.setCalculatedStartDateTime(calculatedStartDateTime);
         workContent.setCalculatedEndDateTime(calculatedEndDateTime);
         workContent.setCalculatedHours(calculatedHours);
         workContent.setAdjustedHours(workContent.getCalculatedHours());

         workContents.add(workContent);
      }

      return workContents;
   }
}
