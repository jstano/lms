package com.stano.planner.util;

public interface Progress {
   void setNumberSteps(int numberSteps);

   void incrementCurrentStep();

   void setMessage(String message);

   void ping();

   void finish(String message);
}
