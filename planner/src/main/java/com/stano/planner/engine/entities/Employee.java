package com.stano.planner.engine.entities;

import org.joda.time.LocalDate;

public class Employee {
   private int id;
   private Property property;
   private String empID;
   private String name;
   private LocalDate hireDate;
   private LocalDate seniorityDate;
   private Double hoursAvailable;

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getEmpID() {
      return empID;
   }

   public String getName() {
      return name;
   }

   public LocalDate getHireDate() {
      return hireDate;
   }

   public LocalDate getSeniorityDate() {
      return seniorityDate;
   }

   public Double getHoursAvailable() {
      return hoursAvailable;
   }
}
