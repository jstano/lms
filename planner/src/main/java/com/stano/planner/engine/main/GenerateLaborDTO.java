package com.stano.planner.engine.main;

import com.stano.planner.engine.entities.GeneratorMode;
import com.stano.planner.engine.entities.PlannerMode;
import com.unifocus.framework.daterange.DateRange;

public class GenerateLaborDTO extends GeneratorParameters {
   private int propertyID;
   private int standardSetID;
   private boolean clearSchedules;
   private boolean calculateKBIs;
   private PlannerMode plannerMode;
   private boolean logCalculations;
   private GeneratorMode generatorMode;
   private boolean generateWithDynamicStandardSets;

   public int getPropertyID() {
      return propertyID;
   }

   public int getStandardSetID() {
      return standardSetID;
   }

   public boolean isClearSchedules() {
      return clearSchedules;
   }

   public boolean isCalculateKBIs() {
      return calculateKBIs;
   }

   public PlannerMode getPlannerMode() {
      return plannerMode;
   }

   public boolean isLogCalculations() {
      return logCalculations;
   }

   public GeneratorMode getGeneratorMode() {
      return generatorMode;
   }

   public boolean isGenerateWithDynamicStandardSets() {
      return generateWithDynamicStandardSets;
   }

   public DateRange getDateRange() {
      return null;
   }
}
