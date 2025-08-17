package com.stano.planner.engine.entities;

import org.joda.time.LocalDate;

public enum PropertyDataKey {
   plannerEngineMaxDurationForDynamicWork(Integer.class, 4),
   overrideCurrentSystemDate(LocalDate.class, null),
   flowAssumptionThreshold(Integer.class, 1),
   syncArrivalTime(Boolean.class, false),
   systemPlannedShiftAudit(Boolean.class, false),
   legacyFlowPatternRounding(Boolean.class, false),
   enableDynamicStandardSets(Boolean.class, false),;

   PropertyDataKey(Class<?> dataType, Object defaultValue) {
      this.dataType = dataType;
      this.defaultValue = defaultValue;
   }

   public Class<?> getDataType() {
      return dataType;
   }

   public Object getDefaultValue() {
      return defaultValue;
   }

   private final Class<?> dataType;
   private final Object defaultValue;
}
