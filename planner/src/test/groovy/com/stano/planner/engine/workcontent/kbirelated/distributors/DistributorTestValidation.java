package com.stano.planner.engine.workcontent.kbirelated.distributors;

import java.util.List;

/**
 * Utility Class to total all the items in the array so we can confirm the Distributor properly allocated all minutes
 */
public class DistributorTestValidation  {


   public double totalItems(List<DistributionItem> items) {

      double total = 0.0;
      for (int indexCounter = 0; indexCounter < items.size(); indexCounter++) {

         total += items.get(indexCounter).getValuePerPeriod();
      }

      return total;
   }

}
