package com.stano.planner.engine.entities;

import java.time.DayOfWeek;
import java.time.LocalTime;

public class ShareWithSchedule {
   private int id;
   private Employee employee;
   private DayOfWeek dayOfWeek;
   private LocalTime startTime;
   private LocalTime endTime;
   private Assignment job;
   private Assignment assignment;

   public int getId() {
      return id;
   }

   public Employee getEmployee() {
      return employee;
   }

   public DayOfWeek getDayOfWeek() {
      return dayOfWeek;
   }

   public LocalTime getStartTime() {
      return startTime;
   }

   public LocalTime getEndTime() {
      return endTime;
   }

   public Assignment getJob() {
      return job;
   }

   public Assignment getAssignment() {
      return assignment;
   }
}
