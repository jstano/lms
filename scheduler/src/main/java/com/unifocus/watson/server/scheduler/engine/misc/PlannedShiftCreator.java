package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.tbx.core.datetimerange.DateTimeRange;
import com.unifocus.watson.common.enums.PlanType;
import com.unifocus.watson.common.enums.ShiftSource;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.PreSchedule;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedule;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeAssignmentChecker;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class PlannedShiftCreator {

   @Autowired
   private EmployeeAssignmentChecker employeeAssignmentChecker;

   public PlannedShift createPlannedShift(RegularSchedule regularSchedule, LocalDate shiftDate) {
      PlannedShift plannedShift = new PlannedShift();

      plannedShift.setJob(regularSchedule.getJob(shiftDate));
      plannedShift.setShiftDate(shiftDate);
      plannedShift.setDateShiftGeneratedFrom(shiftDate);
      plannedShift.setShiftType(PlanType.FORECAST);
      plannedShift.setAssignment(getWorkableAssignment(regularSchedule.getEmployee(), regularSchedule.getAssignment()));
      DateTimeRange dateTimeRange = regularSchedule.getDateTimeRange(shiftDate);
      plannedShift.setStartDateTime(dateTimeRange.getStartDateTime());
      plannedShift.setEndDateTime(dateTimeRange.getEndDateTime());
      plannedShift.setDuration(dateTimeRange.getDuration().getFractionalHours());
      plannedShift.setSource(ShiftSource.AUTO);
      plannedShift.setShiftCategory(plannedShift.getProperty().getDefaultShiftCategory());

      return plannedShift;
   }

   public PlannedShift createPlannedShift(PreSchedule preSchedule) {
      PlannedShift plannedShift = new PlannedShift();

      plannedShift.setJob(preSchedule.getJob());
      plannedShift.setShiftDate(preSchedule.getStartDateTime().toLocalDate());
      plannedShift.setDateShiftGeneratedFrom(preSchedule.getStartDateTime().toLocalDate());
      plannedShift.setShiftType(PlanType.FORECAST);
      plannedShift.setAssignment(getWorkableAssignment(preSchedule.getEmployee(), preSchedule.getAssignment()));
      DateTimeRange dateTimeRange = preSchedule.toDateTimeRange();
      plannedShift.setStartDateTime(dateTimeRange.getStartDateTime());
      plannedShift.setEndDateTime(dateTimeRange.getEndDateTime());
      plannedShift.setDuration(dateTimeRange.getDuration().getFractionalHours());
      plannedShift.setSource(ShiftSource.AUTO);
      plannedShift.setShiftCategory(preSchedule.getShiftCategory());

      return plannedShift;
   }

   public PlannedShift createPlannedShift(EmployeeShift employeeShift) {
      PlannedShift plannedShift = new PlannedShift();

      plannedShift.setJob(employeeShift.getJob());
      plannedShift.setShiftDate(employeeShift.getShiftDate());
      plannedShift.setDateShiftGeneratedFrom(employeeShift.getShiftDate());
      plannedShift.setShiftType(PlanType.FORECAST);
      plannedShift.setAssignment(employeeShift.getAssignment());
      plannedShift.setStartDateTime(employeeShift.getStartDateTime());
      plannedShift.setEndDateTime(employeeShift.getEndDateTime());
      plannedShift.setDuration(employeeShift.getWorkedHours());
      plannedShift.setSource(ShiftSource.AUTO);
      plannedShift.setShiftCategory(employeeShift.getShiftCategory());

      return plannedShift;
   }

   private Assignment getWorkableAssignment(Employee employee, Assignment assignment) {
      if (employeeAssignmentChecker.canEmployeeWorkAssignment(employee, assignment)) {
         return assignment;
      }

      return null;
   }
}
