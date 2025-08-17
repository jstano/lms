package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedule;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeAssignmentChecker;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PlannedShiftMatcher {

   @Autowired
   private EmployeeAssignmentChecker employeeAssignmentChecker;

   public PlannedShift findMatchingPlannedShift(RegularSchedule regularSchedule, LocalDate shiftDate, JobData jobData) {

      Assignment regularScheduleAssignment = getRegularScheduleAssignment(regularSchedule);

      for (PlannedShift plannedShift : jobData.getPlannedShiftsForDate(shiftDate)) {

         if (regularScheduleAssignment != null) {

            if (assignmentsMatch(regularScheduleAssignment, plannedShift) && timesMatch(regularSchedule, plannedShift, shiftDate)) {

               return plannedShift;
            }
         }
         else if (employeeCanWorkPlannedAssignmentAndTimesMatch(regularSchedule, plannedShift, shiftDate)) {

            return plannedShift;
         }
      }

      return null;
   }

   private Assignment getRegularScheduleAssignment(RegularSchedule regularSchedule) {

      if (employeeAssignmentChecker.canEmployeeWorkAssignment(regularSchedule.getEmployee(), regularSchedule.getAssignment())) {
         return regularSchedule.getAssignment();
      }

      return null;
   }

   private boolean employeeCanWorkPlannedAssignmentAndTimesMatch(RegularSchedule regularSchedule, PlannedShift plannedShift, LocalDate shiftDate) {

      return employeeAssignmentChecker.canEmployeeWorkAssignment(regularSchedule.getEmployee(), plannedShift.getAssignment()) && timesMatch(regularSchedule, plannedShift, shiftDate);
   }

   private boolean assignmentsMatch(Assignment regularScheduleAssignment, PlannedShift plannedShift) {

      if (plannedShift.getAssignment() == null) {
         return false;
      }

      return regularScheduleAssignment.getID() == plannedShift.getAssignment().getID();
   }

   private boolean timesMatch(RegularSchedule regularSchedule, PlannedShift plannedShift, LocalDate shiftDate) {

      return regularSchedule.getDateTimeRange(shiftDate).equals(plannedShift.toDateTimeRange());
   }
}
