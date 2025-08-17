package com.stano.planner.engine.entities;

import java.time.LocalDate;

public class JobLaborData {
   private int id;
   private Property property;
   private Assignment job;
   private LocalDate date;
   private Double forecastHours;
   private Double standardHours;

   public JobLaborData(Assignment job, LocalDate shiftDate, Double forecastHours, Double standardHours) {
      this.property = job.getProperty();
      this.job = job;
      this.date = shiftDate;
      this.forecastHours = forecastHours;
      this.standardHours = standardHours;
   }

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public Assignment getJob() {
      return job;
   }

   public void setJob(Assignment job) {
      this.job = job;
   }

   public LocalDate getDate() {
      return date;
   }

   public void setDate(LocalDate date) {
      this.date = date;
   }

   public Double getForecastHours() {
      return forecastHours;
   }

   public void setForecastHours(Double forecastHours) {
      this.forecastHours = forecastHours;
   }

   public Double getStandardHours() {
      return standardHours;
   }

   public void setStandardHours(Double standardHours) {
      this.standardHours = standardHours;
   }
}
