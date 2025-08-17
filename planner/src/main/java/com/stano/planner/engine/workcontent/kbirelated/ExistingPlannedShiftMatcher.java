package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.main.PlannerModel;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.List;

@Component
public class ExistingPlannedShiftMatcher {

   public PlannedShift findMatchingPlannedShift(PlannerModel plannerModel, PlannedShift plannedShiftToMatch) {

      List<PlannedShift> scheduledPlannedShiftsForJob = plannerModel.getScheduledPlannedShiftsForJob(plannedShiftToMatch.getJob());

      for (Iterator<PlannedShift> plannedShiftIterator = scheduledPlannedShiftsForJob.iterator(); plannedShiftIterator.hasNext(); ) {

         PlannedShift existingPlannedShift = plannedShiftIterator.next();

         if (plannedShiftsMatch(existingPlannedShift, plannedShiftToMatch)) {
            plannedShiftIterator.remove();
            return existingPlannedShift;
         }
      }

      if (!plannerModel.isClearSchedules()) {
         List<PlannedShift> pendingShiftRequestPlannedShiftsForJob = plannerModel.getPlannedShiftsWithPendingRequestsForJob(plannedShiftToMatch.getJob());

         for (Iterator<PlannedShift> plannedShiftIterator = pendingShiftRequestPlannedShiftsForJob.iterator(); plannedShiftIterator.hasNext(); ) {

            PlannedShift existingPlannedShift = plannedShiftIterator.next();

            if (plannedShiftsMatch(existingPlannedShift, plannedShiftToMatch)) {
               plannedShiftIterator.remove();
               return existingPlannedShift;
            }
         }
      }

      return null;
   }

   public boolean plannedShiftsMatch(PlannedShift plannedShift1, PlannedShift plannedShift2) {

      if (plannedShift2.getJob().getId() != plannedShift1.getJob().getId()) {
         return false;
      }

      if (plannedShift2.getAssignment() != plannedShift1.getAssignment()) {
         return false;
      }

      if (!plannedShift2.getStartDateTime().equals(plannedShift1.getStartDateTime())) {
         return false;
      }

      if (!plannedShift2.getEndDateTime().equals(plannedShift1.getEndDateTime())) {
         return false;
      }

      if (plannedShift2.getShiftType() != plannedShift1.getShiftType()) {
         return false;
      }

      return true;
   }
}
