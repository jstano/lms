package com.stano.planner.engine.main.model;


import java.time.LocalDate;

public class ProjectedHoursJobLock {

   private final String batchId;
   private final int propertyId;
   private final int jobId;
   private final LocalDate periodStartDate;
   private final LocalDate periodEndDate;

   public ProjectedHoursJobLock(String batchId, int propertyId, int jobId, LocalDate periodStartDate, LocalDate periodEndDate) {

      this.batchId = batchId;
      this.propertyId = propertyId;
      this.jobId = jobId;
      this.periodStartDate = periodStartDate;
      this.periodEndDate = periodEndDate;
   }

   public String getBatchId() {

      return batchId;
   }

   public int getPropertyId() {

      return propertyId;
   }

   public int getJobId() {

      return jobId;
   }

   public LocalDate getPeriodStartDate() {

      return periodStartDate;
   }

   public LocalDate getPeriodEndDate() {

      return periodEndDate;
   }
}
