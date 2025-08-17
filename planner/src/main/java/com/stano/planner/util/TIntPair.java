package com.stano.planner.util;

public class TIntPair {
   private final int value1;
   private final int value2;

   public TIntPair(int value1, int value2) {
      this.value1 = value1;
      this.value2 = value2;
   }

   public int getValue1() {
      return value1;
   }

   public int getValue2() {
      return value2;
   }

   public boolean containsValue(int value) {
      boolean result = false;

      if (value >= value1 && value <= value2) {
         result = true;
      }

      return result;
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      }
      if (!(o instanceof TIntPair)) {
         return false;
      }

      final TIntPair tIntPair = (TIntPair)o;

      if (value1 != tIntPair.value1) {
         return false;
      }
      if (value2 != tIntPair.value2) {
         return false;
      }

      return true;
   }

   @Override
   public int hashCode() {
      int result;
      result = value1;
      result = 29 * result + value2;
      return result;
   }

   @Override
   public String toString() {
      return value1 + " - " + value2;
   }
}
