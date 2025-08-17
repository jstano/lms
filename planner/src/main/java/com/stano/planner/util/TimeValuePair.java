package com.stano.planner.util;

import com.unifocus.framework.numbers.Numbers;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class TimeValuePair implements Cloneable {
   private final LocalTime time;
   private final double value;

   public TimeValuePair(LocalTime time, double value) {
      this.time = time;
      this.value = value;
   }

   public LocalTime getTime() {
      return time;
   }

   public double getValue() {
      return value;
   }

   @Override
   public String toString() {
      return String.format("%s=%s", time.format(DateTimeFormatter.ofPattern("HH:mm")), Numbers.round(value, 4));
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      }
      if (o == null || getClass() != o.getClass()) {
         return false;
      }

      TimeValuePair that = (TimeValuePair)o;

      if (Double.compare(that.value, value) != 0) {
         return false;
      }

      if (!time.equals(that.time)) {
         return false;
      }

      return true;
   }

   @Override
   public int hashCode() {
      int result;
      long temp;
      result = time.hashCode();
      temp = Double.doubleToLongBits(value);
      result = 31 * result + (int)(temp ^ (temp >>> 32));
      return result;
   }

   @Override
   protected Object clone() throws CloneNotSupportedException {
      return super.clone();
   }
}
