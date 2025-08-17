package com.stano.planner.engine.entities;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class KBIStat {
   private int id;
   private KBI kbi;
   private LocalDate date;
   private Property property;
   private Integer estValue;
   private Integer fstValue;
   private Integer adjValue;
   private Integer actValue;
   private Integer fstMAPEInclusive;
   private Integer fstMADInclusive;
   private Integer adjMAPEInclusive;
   private Integer adjMADInclusive;
   private Integer fstMAPEExclusive;
   private Integer fstMADExclusive;
   private Integer adjMAPEExclusive;
   private Integer adjMADExclusive;
   private LocalDateTime lastDateTimeAccuracyCalculated;
   private LocalDateTime lastDateTimeForecastCalculated;

   public int getId() {
      return id;
   }

   public KBI getKbi() {
      return kbi;
   }

   public LocalDate getDate() {
      return date;
   }

   public Property getProperty() {
      return property;
   }

   public Integer getEstValue() {
      return estValue;
   }

   public Integer getFstValue() {
      return fstValue;
   }

   public Integer getAdjValue() {
      return adjValue;
   }

   public Integer getActValue() {
      return actValue;
   }

   public Integer getFstMAPEInclusive() {
      return fstMAPEInclusive;
   }

   public Integer getFstMADInclusive() {
      return fstMADInclusive;
   }

   public Integer getAdjMAPEInclusive() {
      return adjMAPEInclusive;
   }

   public Integer getAdjMADInclusive() {
      return adjMADInclusive;
   }

   public Integer getFstMAPEExclusive() {
      return fstMAPEExclusive;
   }

   public Integer getFstMADExclusive() {
      return fstMADExclusive;
   }

   public Integer getAdjMAPEExclusive() {
      return adjMAPEExclusive;
   }

   public Integer getAdjMADExclusive() {
      return adjMADExclusive;
   }

   public LocalDateTime getLastDateTimeAccuracyCalculated() {
      return lastDateTimeAccuracyCalculated;
   }

   public LocalDateTime getLastDateTimeForecastCalculated() {
      return lastDateTimeForecastCalculated;
   }
}
