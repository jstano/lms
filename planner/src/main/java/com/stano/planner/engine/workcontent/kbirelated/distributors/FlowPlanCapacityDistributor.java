package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.RetentionCapacityUtilization;
import com.stano.planner.engine.main.model.RetentionCapacityUtilizationProvider;
import com.stano.planner.util.Cloner;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
public class FlowPlanCapacityDistributor {

   @Autowired private RetentionCapacityUtilizationProvider retentionCapacityUtilizationProvider;

   public List<DistributionItem> applyCapacityToList(List<DistributionItem> distributionResultList, PlannerModel plannerModel, KBI kbi,
                                                     double workInMinutes, DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      List<DistributionItem> listToUpdate = new Cloner().deepClone(distributionResultList);

      int startingIndex = dateTimeRangeWithPeriodLength.getStartIndex();
      int endingIndex = dateTimeRangeWithPeriodLength.getEndIndex();
      int currentIndex = startingIndex;
      int shiftPeriodCount = endingIndex - startingIndex;

      double carryoverMinutes = 0.0;

      for (int counter = 0; counter < shiftPeriodCount; counter++) {
         DistributionItem itemToUpdate = listToUpdate.get(currentIndex++);
         LocalDate shiftDate = itemToUpdate.getDateTime().toLocalDate();
         LocalTime periodTime = itemToUpdate.getDateTime().toLocalTime();

         RetentionCapacityUtilization result = retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel,
                                                                                                                     kbi,
                                                                                                                     shiftDate,
                                                                                                                     periodTime);

         if (result != null) {

            double netCapacity = result.getCapacity() * result.getUtilization();
            int kbiValue = plannerModel.getKbiValue(kbi, shiftDate);
            double minutesPerGuest = workInMinutes / kbiValue;
            double capacityPerPeriod = Numbers.roundRawHours(netCapacity * minutesPerGuest);
            if (capacityPerPeriod > 0d) {
               carryoverMinutes = applyCapacityToItem(itemToUpdate, carryoverMinutes, capacityPerPeriod);
            }
         }
      }
      return listToUpdate;
   }

   private double applyCapacityToItem(DistributionItem distributionItem, double carryoverMinutes, double capacityPerPeriod) {
      double extraMinutes = (distributionItem.getValuePerPeriod() <= capacityPerPeriod) ? 0 : (distributionItem.getValuePerPeriod() - capacityPerPeriod);

      if (extraMinutes == 0 && carryoverMinutes > 0) {

         double capacityMinusPeriodValue = capacityPerPeriod - distributionItem.getValuePerPeriod();
         double remainder = (carryoverMinutes > capacityMinusPeriodValue) ? capacityMinusPeriodValue : carryoverMinutes;
         distributionItem.addToPeriodValue(remainder);
         carryoverMinutes -= Numbers.roundRawHours(remainder);
         return carryoverMinutes;
      }
      carryoverMinutes += Numbers.roundRawHours(extraMinutes);

      if (carryoverMinutes < 1) {

         return carryoverMinutes;
      }

      double newTotal = distributionItem.getValuePerPeriod() + carryoverMinutes;

      if (newTotal > capacityPerPeriod) {
         carryoverMinutes = (newTotal - distributionItem.getValuePerPeriod());
      }
      distributionItem.subtractFromPeriodValue(extraMinutes);

      return Numbers.roundRawHours(carryoverMinutes);
   }
}
