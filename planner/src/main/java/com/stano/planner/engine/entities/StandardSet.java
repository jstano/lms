package com.stano.planner.engine.entities;

public class StandardSet {
   private int id;
   private String name;
   private boolean generateProjectedHours;
   private boolean generateStandardHours;
   private KBISet kbiSet;

   public int getId() {
      return id;
   }

   public String getName() {
      return name;
   }

   public boolean isGenerateProjectedHours() {
      return generateProjectedHours;
   }

   public boolean isGenerateStandardHours() {
      return generateStandardHours;
   }

   public KBISet getKbiSet() {
      return kbiSet;
   }
}
