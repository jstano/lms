package com.stano.planner.engine.entities;

import java.util.ArrayList;
import java.util.List;

public class KBIConfig {
   private int id;
   private KBI kbi;
   private KBISet kbiSet;
   private KBIType mainType;
   private boolean env;
   private boolean primary;
   private String notes;
   private List<KBIConfigEnvFlowPlan> envFlowPlans = new ArrayList<>();

   public int getId() {
      return id;
   }

   public KBI getKbi() {
      return kbi;
   }

   public KBISet getKbiSet() {
      return kbiSet;
   }

   public KBIType getMainType() {
      return mainType;
   }

   public boolean isEnv() {
      return env;
   }

   public boolean isPrimary() {
      return primary;
   }

   public String getNotes() {
      return notes;
   }

   public List<KBIConfigEnvFlowPlan> getEnvFlowPlans() {
      return envFlowPlans;
   }
}
