package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.util.TimeValuePair;
import com.unifocus.framework.numbers.Numbers;

import java.time.LocalDateTime;

public class DistributionItem {

   private final int period;
   private final LocalDateTime dateTime;
   private double valuePerPeriod;

   public DistributionItem(int period, LocalDateTime dateTime, double valuePerPeriod) {

      this.period = period;
      this.dateTime = dateTime;
      this.valuePerPeriod = valuePerPeriod;
   }

   public int getPeriod() {

      return period;
   }

   public LocalDateTime getDateTime() {

      return dateTime;
   }

   public double getValuePerPeriod() {

      return valuePerPeriod;
   }

   public void setValuePerPeriod(double valueForPeriod) {

      this.valuePerPeriod = valueForPeriod;
   }

   public void addToPeriodValue(double amountToAdd) {

      valuePerPeriod = Numbers.roundPercent(valuePerPeriod + amountToAdd);
   }

   public void subtractFromPeriodValue(double amountToSubtract) {

      this.valuePerPeriod -= amountToSubtract;
   }

   public TimeValuePair toTimeValuePair() {

      return new TimeValuePair(dateTime.toLocalTime(), valuePerPeriod);
   }
}
