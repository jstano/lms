package com.stano.planner.util;

import java.util.Arrays;
import java.util.Collections;

public final class ComparableUtil {
   public static <T extends Comparable<? super T>> boolean isValueWithinMinMaxInclusive(T value, T min, T max) {
      return value.compareTo(min) >= 0 && value.compareTo(max) <= 0;
   }

   public static <T extends Comparable<? super T>> T applyMinMax(T value, T min, T max) {
      return min(max, max(min, value));
   }

   @SafeVarargs
   public static <T extends Comparable<? super T>> T min(T... args) {
      return Collections.min(Arrays.asList(args));
   }

   @SafeVarargs
   public static <T extends Comparable<? super T>> T max(T... args) {
      return Collections.max(Arrays.asList(args));
   }

   private ComparableUtil() {
   }
}
