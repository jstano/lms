package com.stano.planner.engine.workcontent.simplenonflowed;

import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.ShiftSource;
import com.stano.planner.engine.entities.WorkContent;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
class PlannedShiftCreator {
   public List<PlannedShift> createPlannedShiftsFromWorkContents(List<WorkContent> workContents) {
      List<PlannedShift> plannedShifts = new ArrayList<PlannedShift>();

      for (WorkContent workContent : workContents) {
         plannedShifts.add(createPlannedShift(workContent));
      }

      return plannedShifts;
   }

   private PlannedShift createPlannedShift(WorkContent workContent) {
      PlannedShift plannedShift = new PlannedShift();
      plannedShift.setJob(workContent.getJob());
      plannedShift.setShiftType(workContent.getShiftType());
      plannedShift.setShiftDate(workContent.getShiftDate());
      plannedShift.setDateShiftGeneratedFrom(workContent.getShiftDate());
      plannedShift.setStartDateTime(workContent.getCalculatedStartDateTime());
      plannedShift.setEndDateTime(workContent.getCalculatedEndDateTime());
      plannedShift.setDuration(workContent.getCalculatedHours());
      plannedShift.setSource(ShiftSource.AUTO);
      plannedShift.setAssignment(workContent.getAssignment());
      plannedShift.setShiftCategory(plannedShift.getProperty().getDefaultShiftCategory());

      return plannedShift;
   }
}
