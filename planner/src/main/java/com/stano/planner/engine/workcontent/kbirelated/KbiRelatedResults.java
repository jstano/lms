package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.audit.WorkContentLogger;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.WorkContent;

import java.util.ArrayList;
import java.util.List;

public class KbiRelatedResults {

   private final List<PlannedShift> plannedShifts = new ArrayList<PlannedShift>();
   private final List<WorkContent> workContents = new ArrayList<WorkContent>();
   private final WorkContentLogger workContentLogger = new WorkContentLogger();

   public List<PlannedShift> getPlannedShifts() {

      return plannedShifts;
   }

   public List<WorkContent> getWorkContents() {

      return workContents;
   }

   public WorkContentLogger getWorkContentLogger() {

      return workContentLogger;
   }

   public void clear() {

      plannedShifts.clear();
      workContents.clear();
      workContentLogger.getWorkContentLogList().clear();
   }
}
