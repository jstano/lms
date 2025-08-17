package com.stano.planner.engine.workcontent.utlities;

import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.stano.planner.engine.entities.KBI;

import java.util.List;

public class DynamicSpreadService {

   private final KBI kbi;
   private final DateTimeRangeWithPeriodLength shiftDTRangeWithPeriodLength;
   private final List<Integer> dynamicSpreadValues;  //values are stored by period number from the start of the shift.  The period length is determined by the period length on the Planner settings.

   public DynamicSpreadService(KBI kbi, DateTimeRangeWithPeriodLength shiftDTRangeWithPeriodLength, List<Integer> dynamicSpreadValues) {
      this.kbi = kbi;
      this.shiftDTRangeWithPeriodLength = shiftDTRangeWithPeriodLength;
      this.dynamicSpreadValues = dynamicSpreadValues;
   }

   public List<Integer> getDynamicSpreadValues () {
      return dynamicSpreadValues;
   }

   public boolean isEmpty() {
      return !dynamicSpreadValues.stream().filter(dsv -> dsv != 0).findFirst().isPresent();
   }


}
