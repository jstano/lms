package com.stano.planner.engine.entities;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class RevenueCenterPeriod {
   private int id;
   private RevenueCenter revenueCenter;
   private KBI kbi;
   private Unit unit;
   private List<RevenueCenterPeriodStandardSet> revenueCenterPeriodStandardSets = new ArrayList<>();
   private String periodName;
   private int periodNo;
   private Integer forecastAccuracyModerateThreshold;
   private Integer forecastAccuracyCriticalThreshold;

   public int getId() {
      return id;
   }

   public RevenueCenter getRevenueCenter() {
      return revenueCenter;
   }

   public KBI getKbi() {
      return kbi;
   }

   public Unit getUnit() {
      return unit;
   }

   public List<RevenueCenterPeriodStandardSet> getRevenueCenterPeriodStandardSets() {
      return revenueCenterPeriodStandardSets;
   }

   public String getPeriodName() {
      return periodName;
   }

   public int getPeriodNo() {
      return periodNo;
   }

   public Integer getForecastAccuracyModerateThreshold() {
      return forecastAccuracyModerateThreshold;
   }

   public Integer getForecastAccuracyCriticalThreshold() {
      return forecastAccuracyCriticalThreshold;
   }

   public boolean isOpen(StandardSet standardSet, LocalDate date, int kbiValue) {
      RevenueCenterPeriodStandardSet revenueCenterPeriodStandardSet = getRevenuePeriodStandardSet(standardSet);

      CalendarPlan calendarPlan = revenueCenterPeriodStandardSet.getCalendarPlan();
      if (calendarPlan != null && !calendarPlan.isOpenOnDate(date)) {
         return false;
      }

      Optional<RevenueCenterPeriodDay> foundDay = revenueCenterPeriodStandardSet.findDay(date);
      return foundDay.isPresent() && foundDay.get().isOpen() && foundDay.get().getMinVolume() <= kbiValue;
   }

   public RevenueCenterPeriodStandardSet getRevenuePeriodStandardSet(StandardSet standardSet) {
      return revenueCenterPeriodStandardSets.stream()
                                            .filter(revenueCenterPeriodStandardSet -> revenueCenterPeriodStandardSet.getStandardSet().getId() == standardSet.getId())
                                            .findAny()
                                            .get();
   }

   public List<RevenueCenterPeriodStandardSet> getRevenuePeriodStandardSetsForStandardSet(int standardSetId) {
      return revenueCenterPeriodStandardSets.stream()
                                            .filter(revenueCenterPeriodStandardSet -> revenueCenterPeriodStandardSet.getStandardSet().getId() == standardSetId)
                                            .collect(Collectors.toList());
   }
}
