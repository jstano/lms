package com.stano.planner.engine.entities;

public class KBIConfigEnvFlowPlan {
   private int id;
   private KBIConfig kbiConfig;
   private Environment environment;
   private FlowPlan flowPlan;

   public int getId() {
      return id;
   }

   public KBIConfig getKbiConfig() {
      return kbiConfig;
   }

   public Environment getEnvironment() {
      return environment;
   }

   public FlowPlan getFlowPlan() {
      return flowPlan;
   }
}
