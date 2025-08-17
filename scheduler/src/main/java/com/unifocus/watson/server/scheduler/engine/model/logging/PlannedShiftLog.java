package com.unifocus.watson.server.scheduler.engine.model.logging;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;

public class PlannedShiftLog {

   private final PlannedShift plannedShift;
   private final EmployeesWithConflicts employeesWithConflicts = new EmployeesWithConflicts();
   private final RankedEmployees rankedEmployees = new RankedEmployees();

   public PlannedShiftLog(PlannedShift plannedShift) {

      this.plannedShift = plannedShift;
   }

   public PlannedShift getPlannedShift() {

      return plannedShift;
   }

   public EmployeesWithConflicts getEmployeesWithConflicts() {

      return employeesWithConflicts;
   }

   public RankedEmployees getRankedEmployees() {

      return rankedEmployees;
   }
}
