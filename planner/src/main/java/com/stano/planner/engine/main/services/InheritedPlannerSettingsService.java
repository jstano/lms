package com.stano.planner.engine.main.services;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.InheritedPlannerSettings;
import com.stano.planner.engine.entities.MealBreak;
import com.stano.planner.engine.entities.NonMealBreak;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.entities.StandardSet;

public class InheritedPlannerSettingsService {
   private boolean includeStartingNode;

   public PlannerSettings getSettingsIncludingStartingNode(Assignment startingAssignment, StandardSet standardSet) {
      includeStartingNode = true;

      return getInheritedPlannerSettings(startingAssignment, standardSet);
   }

   public PlannerSettings getSettingsExcludingStartingNode(Assignment startingAssignment, StandardSet standardSet) {
      includeStartingNode = false;

      return getInheritedPlannerSettings(startingAssignment, standardSet);
   }


   private PlannerSettings getInheritedPlannerSettings(Assignment startingAssignment, StandardSet standardSet) {
      PlannerSettings inheritedValues = new InheritedPlannerSettings();

      if (includeStartingNode) {
         startWithStartingAssignment(inheritedValues, startingAssignment, standardSet);
      }

      applyParentsAssignmentsToInheritedValues(inheritedValues, startingAssignment, standardSet);
      includePropertiesValues(inheritedValues, standardSet, startingAssignment.getProperty());
      ensureBreaksSetsCorrectly(inheritedValues);
      ensureAllValuesValid(inheritedValues);

      return inheritedValues;
   }

   private void startWithStartingAssignment(PlannerSettings inheritedValues, Assignment startingAssignment, StandardSet standardSet) {
      PlannerSettings startingAssignmentPlannerSettings = startingAssignment.getPlannerSettings(standardSet);
      applyCurrentLevelToInheritedValues(inheritedValues, startingAssignmentPlannerSettings);
   }

   private void applyParentsAssignmentsToInheritedValues(PlannerSettings inheritedValues, Assignment assignment, StandardSet standardSet) {
      Assignment parentAssignment = assignment.getParentAssignment();

      if (parentAssignment == null) {
         return;
      }

      PlannerSettings parentPlannerSettings = parentAssignment.getPlannerSettings(standardSet);

      applyCurrentLevelToInheritedValues(inheritedValues, parentPlannerSettings);
      applyParentsAssignmentsToInheritedValues(inheritedValues, parentAssignment, standardSet);
   }

   private void includePropertiesValues(PlannerSettings inheritedValues, StandardSet standardSet, Property property) {
      PlannerSettings propertyPlannerSettings = property.getPlannerSettings(standardSet);
      applyCurrentLevelToInheritedValues(inheritedValues, propertyPlannerSettings);
   }

   private void applyCurrentLevelToInheritedValues(PlannerSettings inheritedValues, PlannerSettings nodesPlannerSettings) {
      inheritedValues.setStandardType(getInheritedValue(inheritedValues.getStandardType(), nodesPlannerSettings.getStandardType()));
      inheritedValues.setPeriodLength(getInheritedValue(inheritedValues.getPeriodLength(), nodesPlannerSettings.getPeriodLength()));
      inheritedValues.setMinShift(getInheritedValue(inheritedValues.getMinShift(), nodesPlannerSettings.getMinShift()));
      inheritedValues.setMaxShift(getInheritedValue(inheritedValues.getMaxShift(), nodesPlannerSettings.getMaxShift()));
      inheritedValues.setRoundingThresholdBelowOne(getInheritedValue(inheritedValues.getRoundingThresholdBelowOne(),
                                                                     nodesPlannerSettings.getRoundingThresholdBelowOne()));
      inheritedValues.setRoundingThresholdAboveOne(getInheritedValue(inheritedValues.getRoundingThresholdAboveOne(),
                                                                     nodesPlannerSettings.getRoundingThresholdAboveOne()));
      inheritedValues.setMealBreak(getInheritedValue(inheritedValues.getMealBreak(), nodesPlannerSettings.getMealBreak()));
      inheritedValues.setNonMealBreak(getInheritedValue(inheritedValues.getNonMealBreak(), nodesPlannerSettings.getNonMealBreak()));
      inheritedValues.setGenerateLongShifts(getInheritedValue(inheritedValues.getGenerateLongShifts(), nodesPlannerSettings.getGenerateLongShifts()));
      inheritedValues.setLimitShiftToMaxShift(getInheritedValue(inheritedValues.getLimitShiftToMaxShift(), nodesPlannerSettings.getLimitShiftToMaxShift()));
      inheritedValues.setTruncateMaxCoverage(getInheritedValue(inheritedValues.getTruncateMaxCoverage(), nodesPlannerSettings.getTruncateMaxCoverage()));
      inheritedValues.setDefaultNonFlowedDistributionMethod(getInheritedValue(inheritedValues.getDefaultNonFlowedDistributionMethod(),
                                                                              nodesPlannerSettings.getDefaultNonFlowedDistributionMethod()));
      inheritedValues.setEffectiveDates(getInheritedValue(inheritedValues.getEffectiveDates(), nodesPlannerSettings.getEffectiveDates()));
   }

   private <T> T getInheritedValue(T currentInheritedValue, T nodesValue) {
      if (currentInheritedValue != null) {
         return currentInheritedValue;
      }
      else {
         return nodesValue;
      }
   }

   private void ensureBreaksSetsCorrectly(PlannerSettings inheritedValues) {
      if (inheritedValues.getMealBreak() == null) {
         inheritedValues.setMealBreak(MealBreak.withNoBreak());
      }

      if (inheritedValues.getNonMealBreak() == null) {
         inheritedValues.setNonMealBreak(NonMealBreak.withNoBreak());
      }
   }

   private void ensureAllValuesValid(PlannerSettings inheritedValues) {
      checkForNullValue(inheritedValues.getStandardType(), "StandardType");
      checkForNullValue(inheritedValues.getPeriodLength(), "Period Length");
      checkForNullValue(inheritedValues.getMinShift(), "Min Shift");
      checkForNullValue(inheritedValues.getMaxShift(), "Max Shift");
      checkForNullValue(inheritedValues.getRoundingThresholdBelowOne(), "Rounding Threshold Below One");
      checkForNullValue(inheritedValues.getRoundingThresholdAboveOne(), "Rounding Threshold Above One");
      checkForNullValue(inheritedValues.getMealBreak(), "Meal Break");
      checkForNullValue(inheritedValues.getNonMealBreak(), "Non-Meal Break");
      checkForNullValue(inheritedValues.getEffectiveDates(), "Effective Dates");
      checkForNullValue(inheritedValues.getDefaultNonFlowedDistributionMethod(), "Default Non Flowed Distribution Method");
   }

   private <T> void checkForNullValue(T currentInheritedValue, String fieldName) {
      if (currentInheritedValue == null) {
         throw new IllegalStateException("Inherited Planner Settings: " + fieldName + " cannot be null");
      }
   }
}
