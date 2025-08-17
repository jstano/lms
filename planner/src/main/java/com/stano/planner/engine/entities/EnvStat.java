package com.stano.planner.engine.entities;

import java.time.LocalDate;

public class EnvStat {
   private int id;
   private KBI kbi;
   private LocalDate date;
   private Environment forecastEnvironment;
   private Environment actualEnvironment;

   public int getId() {
      return id;
   }

   public KBI getKbi() {
      return kbi;
   }

   public LocalDate getDate() {
      return date;
   }

   public Environment getForecastEnvironment() {
      return forecastEnvironment;
   }

   public Environment getActualEnvironment() {
      return actualEnvironment;
   }
}
