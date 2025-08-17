package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ShiftList {

   private final List<EmployeeShift> employeeShifts = new ArrayList<EmployeeShift>();
   private final List<PlannedShift> plannedShifts = new ArrayList<PlannedShift>();

   public List<EmployeeShift> getEmployeeShifts() {

      return employeeShifts;
   }

   public List<PlannedShift> getPlannedShifts() {

      return plannedShifts;
   }

   public Set<Integer> getEmployeeShiftIDs() {

      Set<Integer> employeeShiftIDs = new HashSet<Integer>(employeeShifts.size());

      for (EmployeeShift employeeShift : employeeShifts) {

         employeeShiftIDs.add(employeeShift.getID());
      }

      return employeeShiftIDs;
   }

   public Set<Integer> getPlannedShiftIDs() {

      Set<Integer> plannedShiftIDs = new HashSet<Integer>(plannedShifts.size());

      for (PlannedShift plannedShift : plannedShifts) {

         if (plannedShift != null) {
            plannedShiftIDs.add(plannedShift.getID());
         }
      }

      return plannedShiftIDs;
   }

   public void addEmployeeShift(EmployeeShift employeeShift) {

      employeeShifts.add(employeeShift);
   }

   public void addPlannedShift(PlannedShift plannedShift) {

      plannedShifts.add(plannedShift);
   }
}
