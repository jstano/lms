package com.stano.planner.engine.entities;

import com.unifocus.framework.daterange.DateRange;
import com.unifocus.framework.daterange.DateRangeType;
import com.unifocus.framework.daterange.WeeklyDateRange;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class Property {
   private int id;
   private String name;
   private String code;
   private int numberRooms;
   private LocalDate periodStartDate;
   private LocalDate periodEndDate;
   private int weekEndDay;
   private int weeksOut;
   private DateRangeType planningPeriodType;
   private int planningPeriodStartDayOfMonth;
   private LocalTime startOfDay;
   private int periodLength;
   private int periodsPerHour;
   private int periodsPerDay;
   private ShiftCategory defaultShiftCategory;
   private StandardSet forecastStandardSet;
   private StandardSet analysisStandardSet;
   private LocalDate planningPeriodEndDate;
   private boolean useActualFlowsForStandardHours;
   private List<PropertyPlannerSettings> propertyPlannerSettings = new ArrayList<PropertyPlannerSettings>();
   private List<StandardSet> standardSets = new ArrayList<>();
   private List<PlannedShiftWeightingCalculator> plannedShiftWeightingCalculators = new ArrayList<>();

   public int getId() {
      return id;
   }

   public String getName() {
      return name;
   }

   public String getCode() {
      return code;
   }

   public int getNumberRooms() {
      return numberRooms;
   }

   public LocalDate getPeriodStartDate() {
      return periodStartDate;
   }

   public LocalDate getPeriodEndDate() {
      return periodEndDate;
   }

   public int getWeekEndDay() {
      return weekEndDay;
   }

   public int getWeeksOut() {
      return weeksOut;
   }

   public DateRangeType getPlanningPeriodType() {
      return planningPeriodType;
   }

   public int getPlanningPeriodStartDayOfMonth() {
      return planningPeriodStartDayOfMonth;
   }

   public LocalTime getStartOfDay() {
      return startOfDay;
   }

   public int getPeriodLength() {
      return periodLength;
   }

   public int getPeriodsPerHour() {
      return periodsPerHour;
   }

   public int getPeriodsPerDay() {
      return periodsPerDay;
   }

   public ShiftCategory getDefaultShiftCategory() {
      return defaultShiftCategory;
   }

   public StandardSet getForecastStandardSet() {
      return forecastStandardSet;
   }

   public StandardSet getAnalysisStandardSet() {
      return analysisStandardSet;
   }

   public LocalDate getPlanningPeriodEndDate() {
      return planningPeriodEndDate;
   }

   public boolean isUseActualFlowsForStandardHours() {
      return useActualFlowsForStandardHours;
   }

   public List<PropertyPlannerSettings> getPropertyPlannerSettings() {
      return propertyPlannerSettings;
   }

   public List<StandardSet> getStandardSets() {
      return standardSets;
   }

   public List<PlannedShiftWeightingCalculator> getPlannedShiftWeightingCalculators() {
      return plannedShiftWeightingCalculators;
   }

   public DateRange getCurrentWeek() {
      return WeeklyDateRange.withEndDate(periodEndDate);
   }

   public PropertyPlannerSettings getPlannerSettings(StandardSet standardSet) {
      for (PropertyPlannerSettings plannerSettings : propertyPlannerSettings) {
         if (plannerSettings.getStandardSet().getId() == standardSet.getId()) {
            return plannerSettings;
         }
      }

      throw new IllegalStateException(String.format("Unable to locate an PropertyPlannerSettings record for property '%s' and StandardSet '%s'",
                                                    getName(),
                                                    standardSet.getName()));
   }
}
