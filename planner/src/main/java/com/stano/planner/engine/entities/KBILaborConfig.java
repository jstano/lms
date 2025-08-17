package com.stano.planner.engine.entities;

public class KBILaborConfig {
   private int id;
   private KBI kbi;
//   private KBISet kbiSet;
//   private KBIType laborKBIType;
//   private KBIClassType kbiClass;
//   private boolean showInWizard;
//   private boolean showInReforecast;
   private FlowPlan flowPlan;
   private FlowPlan actFlowPlan;

   public int getId() {
      return id;
   }

   public KBI getKbi() {
      return kbi;
   }

   public FlowPlan getFlowPlan() {
      return flowPlan;
   }

   public FlowPlan getActFlowPlan() {
      return actFlowPlan;
   }
}
