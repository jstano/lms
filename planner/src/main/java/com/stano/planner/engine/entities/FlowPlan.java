package com.stano.planner.engine.entities;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class FlowPlan {
   private int id;
   private Property property;
   private String name;
   private String code;
   private LocalDate startDate;
   private LocalDate endDate;
   private FlowPattern sunFlowPattern;
   private FlowPattern monFlowPattern;
   private FlowPattern tueFlowPattern;
   private FlowPattern wedFlowPattern;
   private FlowPattern thuFlowPattern;
   private FlowPattern friFlowPattern;
   private FlowPattern satFlowPattern;

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public String getName() {
      return name;
   }

   public String getCode() {
      return code;
   }

   public LocalDate getStartDate() {
      return startDate;
   }

   public LocalDate getEndDate() {
      return endDate;
   }

   public FlowPattern getSunFlowPattern() {
      return sunFlowPattern;
   }

   public FlowPattern getMonFlowPattern() {
      return monFlowPattern;
   }

   public FlowPattern getTueFlowPattern() {
      return tueFlowPattern;
   }

   public FlowPattern getWedFlowPattern() {
      return wedFlowPattern;
   }

   public FlowPattern getThuFlowPattern() {
      return thuFlowPattern;
   }

   public FlowPattern getFriFlowPattern() {
      return friFlowPattern;
   }

   public FlowPattern getSatFlowPattern() {
      return satFlowPattern;
   }

   public FlowPattern getFlowPatternByDate(LocalDate date) {
      DayOfWeek day = date.getDayOfWeek();

      return getFlowPatternByDayOfWeek(day);
   }

   public FlowPattern getFlowPatternByDayOfWeek(DayOfWeek dayOfWeek) {
      switch (dayOfWeek) {
         case SUNDAY:
            return getSunFlowPattern();
         case MONDAY:
            return getMonFlowPattern();
         case TUESDAY:
            return getTueFlowPattern();
         case WEDNESDAY:
            return getWedFlowPattern();
         case THURSDAY:
            return getThuFlowPattern();
         case FRIDAY:
            return getFriFlowPattern();
         case SATURDAY:
            return getSatFlowPattern();
      }
      return null;
   }
}
