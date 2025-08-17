package com.stano.planner.engine.entities;

public enum PlannedShiftWeightingCalculatorType {
   ROOM_PRIORITY(PlannedShiftWeightingCalculatorCategory.WORK_CONTENT, 20),
   CONSTRAINED_WORK(PlannedShiftWeightingCalculatorCategory.WORK_CONTENT, 20),
   PREFERRED_START(PlannedShiftWeightingCalculatorCategory.SHIFT_ALLOCATOR, 30),
   SHIFT_WEIGHTING(PlannedShiftWeightingCalculatorCategory.SHIFT_ALLOCATOR, 30),
   SHIFT_OVERLAP(PlannedShiftWeightingCalculatorCategory.SHIFT_ALLOCATOR, 30),
   TASK_PRIORITY(PlannedShiftWeightingCalculatorCategory.WORK_CONTENT, 20),
   WORK_DURATION(PlannedShiftWeightingCalculatorCategory.WORK_CONTENT, 20);

   public PlannedShiftWeightingCalculatorCategory getPlannedShiftWeightingCalculatorCategory() {
      return plannedShiftWeightingCalculatorCategory;
   }

   public int getDefaultMasterWeightingFactor() {
      return defaultMasterWeightingFactor;
   }

   PlannedShiftWeightingCalculatorType(PlannedShiftWeightingCalculatorCategory plannedShiftWeightingCalculatorCategory,
                                       int defaultMasterWeightingFactor) {
      this.plannedShiftWeightingCalculatorCategory = plannedShiftWeightingCalculatorCategory;
      this.defaultMasterWeightingFactor = defaultMasterWeightingFactor;
   }

   private final PlannedShiftWeightingCalculatorCategory plannedShiftWeightingCalculatorCategory;
   private final int defaultMasterWeightingFactor;
}
