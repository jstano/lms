package com.stano.planner.engine.main;

import com.unifocus.framework.daterange.DateRange;

import java.util.ArrayList;
import java.util.List;

public class GeneratorParameters {
   private DateRange dateRange;
   private int propertyID;
   private int divisionID;
   private int departmentID;
   private int jobID;
   private List<Integer> jobIDs = new ArrayList<Integer>();

   public DateRange getDateRange() {
      return dateRange;
   }

   public void setDateRange(DateRange dateRange) {
      this.dateRange = dateRange;
   }

   public int getPropertyID() {
      return propertyID;
   }

   public void setPropertyID(int propertyID) {
      this.propertyID = propertyID;
   }

   public int getDivisionID() {
      return divisionID;
   }

   public void setDivisionID(int divisionID) {
      this.divisionID = divisionID;
   }

   public int getDepartmentID() {
      return departmentID;
   }

   public void setDepartmentID(int departmentID) {
      this.departmentID = departmentID;
   }

   public int getJobID() {
      return jobID;
   }

   public void setJobID(int jobID) {
      this.jobID = jobID;
   }

   public List<Integer> getJobIDs() {
      return jobIDs;
   }

   public void setJobIDs(List<Integer> jobIDs) {
      if (jobIDs != null) {
         this.jobIDs = jobIDs;
      }
      else {
         this.jobIDs = new ArrayList<Integer>();
      }
   }
}
