package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.PeriodLength;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.CloneServices;
import com.stano.planner.util.TIntPair;

import java.util.List;

public class AssignmentMinMaxToDistributionConverter {
   private static final CloneServices cloneServices = new CloneServices();
   private DistributionItemListCreator distributionItemListCreator = new DistributionItemListCreator();
   private List<DistributionItem> minDistributionItemList;
   private List<DistributionItem> maxDistributionItemList;

   public void populateDistributionListWithMinMaxPerPeriod(List<TIntPair> staffValues,
                                                           GeneratorParameters generatorParameters) {

      minDistributionItemList = distributionItemListCreator.createArray(generatorParameters.getShiftDateRange());
      maxDistributionItemList = cloneServices.deepClone(minDistributionItemList);

      int periodLength = PeriodLength.fromMinutes(generatorParameters.getShiftDateRange().getPeriodLengthInMinutes()).getPeriodsPerHour();
      int incrementSize = PeriodLength.FIVE.getPeriodsPerHour() / periodLength;
      int distributionCounter = 0;
      int itemCounter = 0;

      while (itemCounter < staffValues.size()) {
         if (distributionCounter >= generatorParameters.getShiftDateRange().getIndexRange().getStart()) {
            TIntPair minMaxValue = staffValues.get(itemCounter);
            minDistributionItemList.get(distributionCounter).addToPeriodValue(minMaxValue.getValue1());
            maxDistributionItemList.get(distributionCounter).addToPeriodValue(minMaxValue.getValue2());
         }

         itemCounter += incrementSize;
         distributionCounter++;
      }
   }

   public List<DistributionItem> getMinDistributionItemList() {

      return minDistributionItemList;
   }

   public List<DistributionItem> getMaxDistributionItemList() {

      return maxDistributionItemList;
   }
}
