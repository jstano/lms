package com.stano.planner.engine.workcontent.utlities;

import com.unifocus.framework.numbers.Numbers;
import com.stano.planner.engine.entities.MealBreak;
import com.stano.planner.engine.entities.NonMealBreak;
import com.stano.planner.util.DurationUtils;

import java.time.Duration;

public final class BreakLengthCalculator {

   private BreakLengthCalculator() {}

   public static double calculateBreakInFractionalHours(Duration duration, MealBreak mealBreak, NonMealBreak nonMealBreak) {

      if (mealBreak == null || nonMealBreak == null || duration == null ||
          mealBreak.isNoBreak() && nonMealBreak.isNoBreak()) {
         return 0;
      }

      if (mealBreak.isNoBreak()) {
         return calculateBreakGivenOnlyNonMealBreak(DurationUtils.getFractionalHours(duration), nonMealBreak);
      }

      if (nonMealBreak.isNoBreak()) {
         return calculateBreakGivenOnlyMealBreak(DurationUtils.getFractionalHours(duration), mealBreak);
      }

      return calculateBreakGivenBothBreakTypes(DurationUtils.getFractionalHours(duration), mealBreak, nonMealBreak);
   }

   public static double calculateBreakInFractionalHours(double shiftLength, MealBreak mealBreak, NonMealBreak nonMealBreak) {
      return calculateBreakInFractionalHours(DurationUtils.ofFractionalHours(shiftLength), mealBreak, nonMealBreak);
   }

   public static double calculateProductiveTimeFromTotalDuration(Duration totalDuration, MealBreak mealBreak, NonMealBreak nonMealBreak) {

      if (mealBreak == null || nonMealBreak == null || totalDuration == null ||
          mealBreak.isNoBreak() && nonMealBreak.isNoBreak()) {

         return totalDuration != null ? DurationUtils.getFractionalHours(totalDuration) : 0.0;
      }

      if (nonMealBreak.isNoBreak()) {
         return calculateProductiveTimeGivenMealBreakOnly(DurationUtils.getFractionalHours(totalDuration), mealBreak);
      }

      if (mealBreak.isNoBreak()) {
         return calculateProductiveTimeGivenNonMealBreakOnly(DurationUtils.getFractionalHours(totalDuration), nonMealBreak);
      }

      return calculateProductiveTimeGivenBothBreakTypes(DurationUtils.getFractionalHours(totalDuration), mealBreak, nonMealBreak);
   }

   public static double calculateProductiveTimeFromTotalDuration(double shiftLength, MealBreak mealBreak, NonMealBreak nonMealBreak) {
      return calculateProductiveTimeFromTotalDuration(DurationUtils.ofFractionalHours(shiftLength), mealBreak, nonMealBreak);
   }

   private static double calculateBreakGivenBothBreakTypes(double shiftLength, MealBreak mealBreak, NonMealBreak nonMealBreak) {
      if (shiftLength < nonMealBreak.getBreakEvery()) {
         return 0.0;
      }
      if (shiftLength < mealBreak.getBreakAfter()) {
         return nonMealBreak.getBreakLength();
      }
      if (shiftLength < firstMultipleOfNonMealBreakAfterMealBreak(mealBreak, nonMealBreak)) {
         return nonMealBreak.getBreakLength() + mealBreak.getBreakLength();
      }
      return nonMealBreak.getBreakLength() *2 + mealBreak.getBreakLength();
   }

   private static double calculateBreakGivenOnlyMealBreak(double shiftLength, MealBreak mealBreak) {
      return shiftLength < mealBreak.getBreakAfter() ? 0 : mealBreak.getBreakLength();
   }

   private static double calculateBreakGivenOnlyNonMealBreak(double shiftLength, NonMealBreak nonMealBreak) {

      if (shiftLength < nonMealBreak.getBreakEvery()) {
         return 0;
      }
      int numberOfBreaks = 1;
      double remainingShift = shiftLength - nonMealBreak.getBreakEvery();
      numberOfBreaks += Numbers.truncate(remainingShift / (nonMealBreak.getBreakEvery() + nonMealBreak.getBreakLength()));
      return numberOfBreaks * nonMealBreak.getBreakLength();
   }

   private static double calculateProductiveTimeGivenBothBreakTypes(double shiftLength, MealBreak mealBreak, NonMealBreak nonMealBreak) {
      double productiveTime = shiftLength;
      if (productiveTime >= nonMealBreak.getBreakEvery() + nonMealBreak.getBreakLength()) {
         productiveTime -= nonMealBreak.getBreakLength();
      }

      if (productiveTime >= mealBreak.getBreakAfter() + mealBreak.getBreakLength()) {
         productiveTime -= mealBreak.getBreakLength();
      }

      if (productiveTime >= firstMultipleOfNonMealBreakAfterMealBreak(mealBreak, nonMealBreak) + nonMealBreak.getBreakLength()) {
         productiveTime -= nonMealBreak.getBreakLength();
      }
      return productiveTime;
   }

   private static double calculateProductiveTimeGivenMealBreakOnly(double shiftLength, MealBreak mealBreak) {
      return shiftLength >= mealBreak.getBreakAfter() + mealBreak.getBreakLength() ? shiftLength - mealBreak.getBreakLength() : shiftLength;
   }

   private static double calculateProductiveTimeGivenNonMealBreakOnly(double shiftLength, NonMealBreak nonMealBreak) {

      int totalNumberOfBreaks = Numbers.truncate(shiftLength / (nonMealBreak.getBreakEvery() + nonMealBreak.getBreakLength()));
      return shiftLength - totalNumberOfBreaks * nonMealBreak.getBreakLength();
   }

   private static double firstMultipleOfNonMealBreakAfterMealBreak(MealBreak mealBreak, NonMealBreak nonMealBreak) {
      double multiple = 0;
      while (multiple <= mealBreak.getBreakAfter()) {
         multiple += nonMealBreak.getBreakEvery();
      }
      return multiple;
   }
}
