package com.unifocus.watson.server.scheduler.engine.model.logging;

import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EmployeesWithConflicts {

   private final List<EmployeeLogEntry> employeesWithConflicts = new ArrayList<EmployeeLogEntry>();
   private final Map<EmployeeData, EmployeeLogEntry> employeeDataLogEntryMap = new HashMap<EmployeeData, EmployeeLogEntry>();

   public List<EmployeeLogEntry> getLogEntries() {

      return employeesWithConflicts;
   }

   public void addLogEntry(EmployeeLogEntry employeeLogEntry) {

      employeesWithConflicts.add(employeeLogEntry);

      employeeDataLogEntryMap.put(employeeLogEntry.getEmployeeData(), employeeLogEntry);
   }

   public void removeLogEntry(EmployeeLogEntry employeeLogEntry) {

      employeesWithConflicts.remove(employeeLogEntry);

      employeeDataLogEntryMap.remove(employeeLogEntry.getEmployeeData());
   }

   public void setNotesForEmployee(EmployeeData employeeData, String notes) {

      employeeDataLogEntryMap.get(employeeData).setNotes(notes);
   }
}
