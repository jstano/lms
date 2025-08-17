package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.AssignmentOrder;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.unifocus.tbx.core.ComparatorUtil.*;

public abstract class PlannedShiftSorter {

   public final List<PlannedShift> sortPlannedShifts(ScheduleModel scheduleModel, JobData jobData) {
      Map<LocalDate, List<PlannedShift>> plannedShiftDateMap = createPlannedShiftDateMap(scheduleModel, jobData);
      plannedShiftDateMap.values().forEach(PlannedShiftSorter::performPlannedShiftSortingForSingleDay);
      return flattenPlannedShiftDateMap(plannedShiftDateMap);
   }

   protected abstract Map<LocalDate, List<PlannedShift>> createPlannedShiftDateMap(ScheduleModel scheduleModel, JobData jobData);

   protected abstract List<PlannedShift> flattenPlannedShiftDateMap(Map<LocalDate, List<PlannedShift>> plannedShiftDateMap);

   private static void performPlannedShiftSortingForSingleDay(List<PlannedShift> plannedShifts) {
      Collections.sort(plannedShifts, (plannedShift1, plannedShift2) -> {
         int assignmentComparison = nullEnding(PlannedShiftSorter::compareAssignments).compare(plannedShift1.getAssignment(), plannedShift2.getAssignment());
         return assignmentComparison == 0 ? plannedShift1.getStartDateTime().compareTo(plannedShift2.getStartDateTime()) : assignmentComparison;
      });
   }

   private static int compareAssignments(Assignment assignment1, Assignment assignment2) {
      return nullEnding(PlannedShiftSorter::compareAssignmentOrders).compare(assignment1.getAssignmentOrder(), assignment2.getAssignmentOrder());
   }

   private static int compareAssignmentOrders(AssignmentOrder assignmentOrder1, AssignmentOrder assignmentOrder2) {
      return Integer.compare(assignmentOrder1.getOrderNo(), assignmentOrder2.getOrderNo());
   }
}
