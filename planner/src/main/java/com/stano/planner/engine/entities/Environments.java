package com.stano.planner.engine.entities;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Environments {
   private final List<Environment> dayOfWeekEnvironments;
   private final List<Environment> normalEnvironments;
   private final Map<DayOfWeek, Environment> dayOfWeekEnvironmentMap = new HashMap<DayOfWeek, Environment>();

   public Environments(List<Environment> dayOfWeekEnvironments, List<Environment> normalEnvironments) {
      this.dayOfWeekEnvironments = Collections.unmodifiableList(dayOfWeekEnvironments);
      this.normalEnvironments = Collections.unmodifiableList(normalEnvironments);

      for (Environment environment : dayOfWeekEnvironments) {
         dayOfWeekEnvironmentMap.put(environment.getDayOfWeek(), environment);
      }
   }

   public List<Environment> getDayOfWeekEnvironments() {
      return dayOfWeekEnvironments;
   }

   public List<Environment> getNormalEnvironments() {
      return normalEnvironments;
   }

   public Environment getEnvironmentForDayOfWeek(DayOfWeek dayOfWeek) {
      Environment environment = dayOfWeekEnvironmentMap.get(dayOfWeek);

      if (environment != null) {
         return environment;
      }

      throw new IllegalStateException(String.format("Unable to locate an Environment for the Day Of Week (%s)", dayOfWeek.name()));
   }

   public Environment getEnvironmentForDate(LocalDate date) {
      return getEnvironmentForDayOfWeek(date.getDayOfWeek());
   }
}
