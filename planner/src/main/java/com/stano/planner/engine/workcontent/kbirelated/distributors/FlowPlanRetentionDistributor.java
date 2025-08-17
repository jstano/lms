package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.RetentionCapacityUtilization;
import com.stano.planner.engine.main.model.RetentionCapacityUtilizationProvider;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class FlowPlanRetentionDistributor {

   @Autowired private RetentionCapacityUtilizationProvider retentionCapacityUtilizationProvider;
   @Autowired private DistributionItemListCreator distributionItemListCreator;

   public List<DistributionItem> applyRetentionToList(List<DistributionItem> flowPatternPeriods,
                                                      PlannerModel plannerModel,
                                                      KBI kbi,
                                                      int periodLength) {

      List<DistributionItem> flowPatternPeriodsWithRetentionApplied = distributionItemListCreator.cloneAndResetArray(flowPatternPeriods);

      for (int periodIndex = 0; periodIndex < flowPatternPeriods.size(); periodIndex++) {
         DistributionItem itemToCopy = flowPatternPeriods.get(periodIndex);
         if (itemToCopy.getValuePerPeriod() > 0) {
            RetentionCapacityUtilization retentionCapacityUtilization = getRetentionCapacityUtilization(plannerModel, kbi, itemToCopy);
            IntStream.rangeClosed(periodIndex,
                                  calculateRetentionEndIndex(retentionCapacityUtilization, periodLength, periodIndex, flowPatternPeriods.size()))
                     .forEach(i -> flowPatternPeriodsWithRetentionApplied.get(i)
                                                                         .addToPeriodValue(Numbers.roundPercent(itemToCopy.getValuePerPeriod())));
         }
      };

      return flowPatternPeriodsWithRetentionApplied;
   }

   private RetentionCapacityUtilization getRetentionCapacityUtilization(PlannerModel plannerModel, KBI kbi, DistributionItem distributionItem) {

      LocalDate shiftDate = distributionItem.getDateTime().toLocalDate();
      LocalTime periodTime = distributionItem.getDateTime().toLocalTime();

      return retentionCapacityUtilizationProvider.findRetentionCapacityUtilization(plannerModel,
                                                                                   kbi,
                                                                                   shiftDate,
                                                                                   periodTime);
   }

   private int computeNumberOfAdditionalPeriodsToRetainWork(int periodLength,
                                                            RetentionCapacityUtilization retentionCapacityUtilization) {

      double retentionInSeconds = retentionCapacityUtilization.getRetention() * DateTimeConstants.SECONDS_PER_HOUR;
      double periodLengthInSeconds = DateTimeConstants.SECONDS_PER_MINUTE * periodLength;
      int additionalPeriods = (int)Math.ceil(retentionInSeconds / periodLengthInSeconds) - 1;
      return additionalPeriods < 0 ? 0 : additionalPeriods;
   }

   private int calculateRetentionEndIndex(RetentionCapacityUtilization retentionCapacityUtilization,
                                          int periodLength,
                                          int periodIndex,
                                          int flowPatternPeriodSize) {

      int numberOfAdditionalPeriodsToRetainWork = retentionCapacityUtilization == null ? 0 :
                                                  computeNumberOfAdditionalPeriodsToRetainWork(periodLength,
                                                                                               retentionCapacityUtilization);
      return periodIndex + numberOfAdditionalPeriodsToRetainWork >= flowPatternPeriodSize ? flowPatternPeriodSize - 1 :
             periodIndex + numberOfAdditionalPeriodsToRetainWork;
   }
}
