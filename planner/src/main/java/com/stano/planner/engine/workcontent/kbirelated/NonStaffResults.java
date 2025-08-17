package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;

import java.util.List;

public class NonStaffResults {

   private final List<DistributionItem> nonStaffWorkMinutesPerPeriod;
   private final List<DistributionItem> nonStaffBodiesAfterBreaksApplied;

   public NonStaffResults(List<DistributionItem> nonStaffWorkMinutesPerPeriod, List<DistributionItem> nonStaffBodiesAfterBreaksApplied) {

      this.nonStaffWorkMinutesPerPeriod = nonStaffWorkMinutesPerPeriod;
      this.nonStaffBodiesAfterBreaksApplied = nonStaffBodiesAfterBreaksApplied;
   }

   public List<DistributionItem> getNonStaffWorkMinutesPerPeriod() {

      return nonStaffWorkMinutesPerPeriod;
   }

   public List<DistributionItem> getNonStaffBodiesAfterBreaksApplied() {

      return nonStaffBodiesAfterBreaksApplied;
   }
}
