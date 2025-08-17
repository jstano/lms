package com.stano.planner.util;

import java.time.Duration;

public class DurationUtils {
   public static double getFractionalHours(Duration duration) {
      return duration.toMinutes() / 60.0;
   }

   public static Duration ofFractionalHours(double fractionalHours) {
      return Duration.ofSeconds((long)(fractionalHours * 3600));
   }
}
