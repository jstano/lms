package com.stano.planner.engine.main.model;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.KBI;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class EnvironmentData {
   private final Map<Integer, Map<LocalDate, Environment>> envStatMap = new HashMap<Integer, Map<LocalDate, Environment>>();

   public Environment getEnvironmentForKBIAndDate(KBI kbi, LocalDate date) {
      Map<LocalDate, Environment> environmentMap = envStatMap.get(kbi.getId());

      if (environmentMap != null) {
         return environmentMap.get(date);
      }

      return null;
   }

   public void add(KBI kbi, LocalDate date, Environment environment) {
      Map<LocalDate, Environment> environmentMap = envStatMap.computeIfAbsent(kbi.getId(), k -> new HashMap<>());
      environmentMap.put(date, environment);
   }
}
