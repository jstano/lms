package com.stano.planner.engine.main.model;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.KbiId;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class EnvironmentData {
   private final Map<KbiId, Map<LocalDate, Environment>> envStatMap = new HashMap<KbiId, Map<LocalDate, Environment>>();

   public Environment getEnvironmentForKBIAndDate(KBI kbi, LocalDate date) {
      Map<LocalDate, Environment> environmentMap = envStatMap.get(kbi.id());

      if (environmentMap != null) {
         return environmentMap.get(date);
      }

      return null;
   }

   public void add(KBI kbi, LocalDate date, Environment environment) {
      Map<LocalDate, Environment> environmentMap = envStatMap.computeIfAbsent(kbi.id(), k -> new HashMap<>());
      environmentMap.put(date, environment);
   }
}
