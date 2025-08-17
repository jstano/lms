package com.unifocus.watson.server.scheduler.engine.model.logging;

import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;

public class EmployeeLogEntry {

   private final EmployeeData employeeData;
   private String notes;

   public EmployeeLogEntry(EmployeeData employeeData) {

      this.employeeData = employeeData;
   }

   public EmployeeData getEmployeeData() {

      return employeeData;
   }

   public String getNotes() {

      return notes;
   }

   public void setNotes(String notes) {

      this.notes = notes;
   }
}
