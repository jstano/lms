package com.stano.planner.engine.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PropertyPlannerSettings implements PlannerSettings {
   private static final LocalDate DEFAULT_EFFECTIVE_START_DATE = LocalDate.of(2000, 1, 1);
   private static final LocalDate DEFAULT_EFFECTIVE_END_DATE = LocalDate.of(2000, 12, 31);

   private int id;
   private Property property;
   private StandardSet standardSet;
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

   public int getId() {
      return id;
   }

   public Property getProperty() {
      return property;
   }

   public StandardSet getStandardSet() {
      return standardSet;
   }

   @Override
   public StandardType getStandardType() {
      return StandardType.NONE;
   }

   @Override
   public void setStandardType(StandardType standardType) {
      throw new UnsupportedOperationException("setStandardType is not applicable for the PropertyPlannerSettings class");
   }

   public Integer getPeriodLength() {
      return periodLength;
   }

   @Override
   public void setPeriodLength(Integer periodLength) {
      this.periodLength = periodLength;
   }

   public Double getMinShift() {
      return minShift;
   }

   @Override
   public void setMinShift(Double minShift) {
      this.minShift = minShift;
   }

   public Double getMaxShift() {
      return maxShift;
   }

   @Override
   public void setMaxShift(Double maxShift) {
      this.maxShift = maxShift;
   }

   public Double getRoundingThresholdBelowOne() {
      return roundingThresholdBelowOne;
   }

   @Override
   public void setRoundingThresholdBelowOne(Double roundingThresholdBelowOne) {
      this.roundingThresholdBelowOne = roundingThresholdBelowOne;
   }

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
   public List<AssignmentEffectiveDate> getEffectiveDates() {
      AssignmentEffectiveDate defaultPropertyEffectiveDate = new AssignmentEffectiveDate();
      defaultPropertyEffectiveDate.setStartDate(DEFAULT_EFFECTIVE_START_DATE);
      defaultPropertyEffectiveDate.setEndDate(DEFAULT_EFFECTIVE_END_DATE);

      List<AssignmentEffectiveDate> defaultEffectiveDates = new ArrayList<AssignmentEffectiveDate>();
      defaultEffectiveDates.add(defaultPropertyEffectiveDate);

      return defaultEffectiveDates;
   }

   @Override
   public void setEffectiveDates(List<AssignmentEffectiveDate> effectiveDates) {

   }

   public Double getMealBreakAfter() {
      return mealBreakAfter;
   }

   public Double getMealBreakLength() {
      return mealBreakLength;
   }

   public Double getNonMealBreakEvery() {
      return nonMealBreakEvery;
   }

   public Double getNonMealBreakLength() {
      return nonMealBreakLength;
   }

   public Boolean getGenerateLongShifts() {
      return generateLongShifts;
   }

   @Override
   public void setGenerateLongShifts(Boolean generateLongShifts) {
      this.generateLongShifts = generateLongShifts;
   }

   public Boolean getLimitShiftToMaxShift() {
      return limitShiftToMaxShift;
   }

   @Override
   public void setLimitShiftToMaxShift(Boolean limitShiftToMaxShift) {
      this.limitShiftToMaxShift = limitShiftToMaxShift;
   }

   public Boolean getTruncateMaxCoverage() {
      return truncateMaxCoverage;
   }

   @Override
   public void setTruncateMaxCoverage(Boolean truncateMaxCoverage) {
      this.truncateMaxCoverage = truncateMaxCoverage;
   }

   public NonFlowedDistributionMethod getDefaultNonFlowedDistributionMethod() {
      return defaultNonFlowedDistributionMethod;
   }

   @Override
   public void setDefaultNonFlowedDistributionMethod(NonFlowedDistributionMethod defaultNonFlowedDistributionMethod) {
      this.defaultNonFlowedDistributionMethod = defaultNonFlowedDistributionMethod;
   }
}
