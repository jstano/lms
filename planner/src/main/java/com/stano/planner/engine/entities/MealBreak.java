package com.stano.planner.engine.entities;

public class MealBreak {
   private double breakAfter;
   private double breakLength;

   public static MealBreak withNoBreak() {
      return new MealBreak(-1.0, -1.0);
   }

   public MealBreak(double breakAfter, double breakLength) {
      this.breakAfter = breakAfter;
      this.breakLength = breakLength;
   }

   public double getBreakAfter() {
      return breakAfter;
   }

   public void setBreakAfter(double breakAfter) {
      this.breakAfter = breakAfter;
   }

   public double getBreakLength() {
      return breakLength;
   }

   public void setBreakLength(double breakLength) {
      this.breakLength = breakLength;
   }

   public boolean isNoBreak() {
      return breakAfter < 0 || breakLength < 0;
   }
}
