package com.stano.planner.engine.entities;

public enum GeneratorMode {
   WORK_CONTENT_ONLY(false),
   FULL_PLAN_CLEAR_SCHEDULED(true),
   FULL_PLAN_KEEP_SCHEDULED(false),
   UPDATE_PLAN(false),
   REFLOW_PLAN(false),
   REFLOW_PLAN_NO_RECALC_WORK(false);

   private final boolean willClearSchedules;

   GeneratorMode(boolean willClearSchedules) {
      this.willClearSchedules = willClearSchedules;
   }

   public boolean willClearSchedules() {
      return willClearSchedules;
   }
}
