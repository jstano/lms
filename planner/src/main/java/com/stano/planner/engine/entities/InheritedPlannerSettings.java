package com.stano.planner.engine.entities;

import java.util.List;

public class InheritedPlannerSettings implements PlannerSettings {
   private StandardType standardType;
   private Integer periodLength;
   private Double minShift;
   private Double maxShift;
   private Double roundingThresholdBelowOne;
   private Double roundingThresholdAboveOne;
   private Double mealBreakAfter;
   private Double mealBreakLength;
   private Double nonMealBreakEvery;
   private Double nonMealBreakLength;
   private Boolean generateLongShifts;
   private Boolean limitShiftToMaxShift;
   private Boolean truncateMaxCoverage;
   private NonFlowedDistributionMethod defaultNonFlowedDistributionMethod;
   private List<AssignmentEffectiveDate> effectiveDates;

   @Override
   public StandardType getStandardType() {
      return standardType;
   }

   @Override
   public void setStandardType(StandardType standardType) {
      this.standardType = standardType;
   }

   @Override
   public Integer getPeriodLength() {
      return periodLength;
   }

   @Override
   public void setPeriodLength(Integer periodLength) {
      this.periodLength = periodLength;
   }

   @Override
   public Double getMinShift() {
      return minShift;
   }

   @Override
   public void setMinShift(Double minShift) {
      this.minShift = minShift;
   }

   @Override
   public Double getMaxShift() {
      return maxShift;
   }

   @Override
   public void setMaxShift(Double maxShift) {
      this.maxShift = maxShift;
   }

   @Override
   public Double getRoundingThresholdBelowOne() {
      return roundingThresholdBelowOne;
   }

   @Override
   public void setRoundingThresholdBelowOne(Double roundingThresholdBelowOne) {
      this.roundingThresholdBelowOne = roundingThresholdBelowOne;
   }

   @Override
   public Double getRoundingThresholdAboveOne() {
      return roundingThresholdAboveOne;
   }

   @Override
   public void setRoundingThresholdAboveOne(Double roundingThresholdAboveOne) {
      this.roundingThresholdAboveOne = roundingThresholdAboveOne;
   }

   @Override
   public MealBreak getMealBreak() {
      if (mealBreakAfter != null && mealBreakLength != null) {
         return new MealBreak(mealBreakAfter, mealBreakLength);
      }

      return null;
   }

   @Override
   public void setMealBreak(MealBreak mealBreak) {
      if (mealBreak != null) {
         mealBreakAfter = mealBreak.getBreakAfter();
         mealBreakLength = mealBreak.getBreakLength();
      }
      else {
         mealBreakAfter = null;
         mealBreakLength = null;
      }
   }

   @Override
   public NonMealBreak getNonMealBreak() {
      if (nonMealBreakEvery != null && nonMealBreakLength != null) {
         return new NonMealBreak(nonMealBreakEvery, nonMealBreakLength);
      }
      return null;
   }

   @Override
   public void setNonMealBreak(NonMealBreak nonMealBreak) {
      if (nonMealBreak != null) {
         nonMealBreakEvery = nonMealBreak.getBreakEvery();
         nonMealBreakLength = nonMealBreak.getBreakLength();
      }
      else {
         nonMealBreakEvery = null;
         nonMealBreakLength = null;
      }
   }

   @Override
   public Boolean getGenerateLongShifts() {
      return generateLongShifts;
   }

   @Override
   public void setGenerateLongShifts(Boolean generateLongShifts) {
      this.generateLongShifts = generateLongShifts;
   }

   @Override
   public Boolean getLimitShiftToMaxShift() {
      return limitShiftToMaxShift;
   }

   @Override
   public void setLimitShiftToMaxShift(Boolean limitShiftToMaxShift) {
      this.limitShiftToMaxShift = limitShiftToMaxShift;
   }

   @Override
   public Boolean getTruncateMaxCoverage() {
      return truncateMaxCoverage;
   }

   @Override
   public void setTruncateMaxCoverage(Boolean truncateMaxCoverage) {
      this.truncateMaxCoverage = truncateMaxCoverage;
   }

   @Override
   public NonFlowedDistributionMethod getDefaultNonFlowedDistributionMethod() {
      return defaultNonFlowedDistributionMethod;
   }

   @Override
   public void setDefaultNonFlowedDistributionMethod(NonFlowedDistributionMethod defaultNonFlowedDistributionMethod) {
      this.defaultNonFlowedDistributionMethod = defaultNonFlowedDistributionMethod;
   }

   @Override
   public List<AssignmentEffectiveDate> getEffectiveDates() {
      return effectiveDates;
   }

   @Override
   public void setEffectiveDates(List<AssignmentEffectiveDate> effectiveDates) {
      this.effectiveDates = effectiveDates;
   }
}
