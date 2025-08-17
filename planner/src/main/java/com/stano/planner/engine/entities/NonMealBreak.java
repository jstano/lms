package com.stano.planner.engine.entities;

public class NonMealBreak {
   private double breakEvery;
   private double breakLength;

   public static NonMealBreak withNoBreak() {
      return new NonMealBreak(-1.0, -1.0);
   }

   public NonMealBreak(double breakEvery, double breakLength) {
      this.breakEvery = breakEvery;
      this.breakLength = breakLength;
   }

   public double getBreakEvery() {
      return breakEvery;
   }

   public void setBreakEvery(double breakEvery) {
      this.breakEvery = breakEvery;
   }

   public double getBreakLength() {
      return breakLength;
   }

   public void setBreakLength(double breakLength) {
      this.breakLength = breakLength;
   }

   public boolean isNoBreak() {
      return breakEvery < 0 || breakLength < 0;
   }
}
