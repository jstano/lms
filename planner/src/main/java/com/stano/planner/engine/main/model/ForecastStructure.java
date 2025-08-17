package com.stano.planner.engine.main.model;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.RevenueCenter;
import com.stano.planner.engine.entities.RevenueCenterPeriod;
import com.stano.planner.engine.entities.StandardSet;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ForecastStructure {
   private final List<KBI> kbis;
   private final List<RevenueCenter> revenueCenters;

   public ForecastStructure(List<KBI> kbis, List<RevenueCenter> revenueCenters) {
      this.kbis = kbis;
      this.revenueCenters = revenueCenters;
   }

   public List<KBI> getKbis() {
      return kbis;
   }

   public List<RevenueCenter> getRevenueCenters() {
      return revenueCenters;
   }

   public boolean kbiIsOpen(KBI kbi, StandardSet standardSet, LocalDate shiftDate, int kbiValue) {
      Optional<RevenueCenterPeriod> revenueCenterPeriod = findMatchingRevenueCenterPeriod(kbi);

      if (revenueCenterPeriod.isPresent()) {
         return revenueCenterPeriod.get().isOpen(standardSet, shiftDate, kbiValue);
      }

      return true;
   }

   public Optional<RevenueCenterPeriod> findMatchingRevenueCenterPeriod(KBI kbi) {

      for (RevenueCenter revenueCenter : revenueCenters) {
         for (RevenueCenterPeriod revenueCenterPeriod : revenueCenter.getRevenueCenterPeriods()) {
            if (revenueCenterPeriod.getKbi().getId() == kbi.getId()) {
               return Optional.of(revenueCenterPeriod);
            }
         }
      }

      return Optional.empty();
   }
}
