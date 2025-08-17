package com.stano.planner.engine.entities;

import java.util.List;

public interface PlannerSettings {
   StandardType getStandardType();

   void setStandardType(StandardType standardType);

   Integer getPeriodLength();

   void setPeriodLength(Integer periodLength);

   Double getMinShift();

   void setMinShift(Double minShift);

   Double getMaxShift();

   void setMaxShift(Double maxShift);

   Double getRoundingThresholdBelowOne();

   void setRoundingThresholdBelowOne(Double roundingThresholdBelowOne);

   Double getRoundingThresholdAboveOne();

   void setRoundingThresholdAboveOne(Double roundingThresholdAboveOne);

   MealBreak getMealBreak();

   void setMealBreak(MealBreak mealBreak);

   NonMealBreak getNonMealBreak();

   void setNonMealBreak(NonMealBreak nonMealBreak);

   List<AssignmentEffectiveDate> getEffectiveDates();

   void setEffectiveDates(List<AssignmentEffectiveDate> effectiveDates);

   Boolean getGenerateLongShifts();

   void setGenerateLongShifts(Boolean generateLongShifts);

   Boolean getLimitShiftToMaxShift();

   void setLimitShiftToMaxShift(Boolean limitShiftToMaxShift);

   Boolean getTruncateMaxCoverage();

   void setTruncateMaxCoverage(Boolean truncateMaxCoverage);

   NonFlowedDistributionMethod getDefaultNonFlowedDistributionMethod();

   void setDefaultNonFlowedDistributionMethod(NonFlowedDistributionMethod defaultNonFlowedDistributionMethod);
}
