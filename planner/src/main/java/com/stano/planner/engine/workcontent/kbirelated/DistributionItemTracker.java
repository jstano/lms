package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.ComparableUtil;
import com.stano.planner.util.DurationUtils;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.datetimerange.DateTimeRange;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public final class DistributionItemTracker {

   private static final int MAX_VALUE = Integer.MAX_VALUE;

   public static WorkContentTrackerBean findFirstNonZeroDistributionItem(List<DistributionItem> bodiesPerPeriod, GeneratorParameters generatorParameters) {

      if (bodiesPerPeriod == null || bodiesPerPeriod.isEmpty()) {
         return null;
      }

      WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters);

      for (DistributionItem currentItem : bodiesPerPeriod) {

         if ((int)currentItem.getValuePerPeriod() > 0) {
            workContentTrackerBean.setStartDateTime(currentItem.getDateTime());
            workContentTrackerBean.setMinValue((int)currentItem.getValuePerPeriod());
            return workContentTrackerBean;
         }
      }

      return null;
   }

   public static void adjustForMinShift(WorkContentTrackerBean workContentTrackerBean,
                                        LocalDateTime shiftEndDateTime,
                                        GeneratorParameters generatorParameters) {

      double minShift = ComparableUtil.min(generatorParameters.getPlannerSettings().getMinShift(),
                                           generatorParameters.getAssignmentShiftDetail().getShiftLength());

      DateTimeRange workDTRange = workContentTrackerBean.getDateTimeRange();
      LocalDateTime maxEndDT = ComparableUtil.max(shiftEndDateTime, workDTRange.getEndDateTime());
      Duration workDTDuration = workDTRange.getDuration();
      if (DurationUtils.getFractionalHours(workDTDuration) >= minShift) {
         return;
      }

      int minutesToExtendEndPoint = ((int)(minShift * DateTimeConstants.MINUTES_PER_HOUR)) - (int)workDTDuration.toMinutes();
      workContentTrackerBean.setEndDateTime(ComparableUtil.min(maxEndDT, workDTRange.getEndDateTime().plusMinutes(minutesToExtendEndPoint)));

      DateTimeRange extendedWorkDTRange = workContentTrackerBean.getDateTimeRange();
      Duration extendedWorkDTDuration = extendedWorkDTRange.getDuration();
      if (DurationUtils.getFractionalHours(extendedWorkDTDuration) < minShift) {
         int minutesToExtendStartPoint = ((int)(minShift * DateTimeConstants.MINUTES_PER_HOUR)) - (int)extendedWorkDTDuration.toMinutes();
         workContentTrackerBean.setStartDateTime(extendedWorkDTRange.getStartDateTime().minusMinutes(minutesToExtendStartPoint));
      }
   }

   public static void findWorkContentEndpoint(WorkContentTrackerBean workContentTrackerBean,
                                              List<DistributionItem> bodiesPerPeriod,
                                              GeneratorParameters generatorParameters) {

      int endingIndex = workContentTrackerBean.getStartingIndex();
      while (endingIndex < bodiesPerPeriod.size() &&
             bodiesPerPeriod.get(endingIndex).getValuePerPeriod() > 0) {
         endingIndex ++;
      }
      workContentTrackerBean.setEndDateTime(bodiesPerPeriod.get(endingIndex -1).getDateTime().plusMinutes(generatorParameters.getPlannerSettings().getPeriodLength()));
   }

   public static void findPlannedShiftEndpoint(WorkContentTrackerBean workContentTrackerBean,
                                               GeneratorParameters generatorParameters,
                                               List<DistributionItem> bodiesPerPeriod) {

      double maxShiftLength = generatorParameters.getPlannerSettings().getMaxShift();
      int periodsPerHour = DateTimeConstants.MINUTES_PER_HOUR / generatorParameters.getPlannerSettings().getPeriodLength();

      int maxShiftLengthInPeriods = (int)(maxShiftLength * periodsPerHour);

      int startingIndex = workContentTrackerBean.getStartingIndex();

      LocalDateTime startDateTime = workContentTrackerBean.getStartDateTime();

      if (workContentTrackerBean.getStartDateTime().toLocalDate().isAfter(startDateTime.toLocalDate())) {
         startingIndex += generatorParameters.getPeriodsPerDay();
      }

      int endingIndex = startingIndex;
      while (endingIndex < bodiesPerPeriod.size() &&
             endingIndex - startingIndex < maxShiftLengthInPeriods &&
             bodiesPerPeriod.get(endingIndex).getValuePerPeriod() > 0) {
         endingIndex++;
      }
      workContentTrackerBean.setEndDateTime(bodiesPerPeriod.get(endingIndex -1).getDateTime().plusMinutes(generatorParameters.getPlannerSettings().getPeriodLength()));
   }

   public static void findPlannedLongShiftEndpoint(WorkContentTrackerBean workContentTrackerBean,
                                                   GeneratorParameters generatorParameters,
                                                   List<DistributionItem> bodiesPerPeriod) {

      int maxShiftLengthInPeriods = generatorParameters.getMaxShiftLengthInPeriods();
      boolean endpointOutsidePeriods = workContentTrackerBean.getStartingIndex() + maxShiftLengthInPeriods >= bodiesPerPeriod.size();
      int maxEndingIndex = endpointOutsidePeriods ? bodiesPerPeriod.size() : workContentTrackerBean.getStartingIndex() + maxShiftLengthInPeriods;
      LocalDateTime newEndDateTime = endpointOutsidePeriods ?
                                     bodiesPerPeriod.get(maxEndingIndex - 1).getDateTime() :
                                     bodiesPerPeriod.get(maxEndingIndex).getDateTime();
      if (!endpointOutsidePeriods) {
         for (int index = maxEndingIndex - 1; index > workContentTrackerBean.getStartingIndex(); index--) {
            int bodies = (int)bodiesPerPeriod.get(index).getValuePerPeriod();

            if (bodies > 0) {
               break;
            }

            newEndDateTime = newEndDateTime.minusMinutes(generatorParameters.getPlannerSettings().getPeriodLength());
         }
      }

      workContentTrackerBean.setEndDateTime(newEndDateTime);
   }

   public static void findMinimumValueInRange(WorkContentTrackerBean workContentTrackerBean, List<DistributionItem> bodiesPerPeriod) {

      int minValue = (int)bodiesPerPeriod.get(workContentTrackerBean.getStartingIndex()).getValuePerPeriod();
      workContentTrackerBean.setMinValue(minValue);

      for (int index = workContentTrackerBean.getStartingIndex(); index < workContentTrackerBean.getEndingIndex(); index++) {
         if ((bodiesPerPeriod.get(index).getValuePerPeriod() < MAX_VALUE) && (bodiesPerPeriod.get(index).getValuePerPeriod() < minValue)) {
            minValue = (int)bodiesPerPeriod.get(index).getValuePerPeriod();
            workContentTrackerBean.setMinValue((int)bodiesPerPeriod.get(index).getValuePerPeriod());
         }
      }
   }

   public static void findPlannedShiftMinimumValueInRange(WorkContentTrackerBean workContentTrackerBean, List<DistributionItem> bodiesPerPeriod) {

      int minValue = workContentTrackerBean.getMinValue();

      for (int counter = workContentTrackerBean.getStartingIndex(); counter < workContentTrackerBean.getEndingIndex(); counter++) {

         if ((bodiesPerPeriod.get(counter).getValuePerPeriod() < MAX_VALUE) && (bodiesPerPeriod.get(counter)
                                                                                               .getValuePerPeriod() < minValue) && (bodiesPerPeriod.get(counter)
                                                                                                                                                   .getValuePerPeriod() > 0)) {
            minValue = (int)bodiesPerPeriod.get(counter).getValuePerPeriod();
            workContentTrackerBean.setMinValue((int)bodiesPerPeriod.get(counter).getValuePerPeriod());
         }
      }
   }

   public static void deductMinimumValueFromListItems(List<DistributionItem> bodiesPerPeriod, WorkContentTrackerBean workContentTrackerBean) {

      for (int counter = workContentTrackerBean.getStartingIndex(); counter < workContentTrackerBean.getEndingIndex(); counter++) {
         if (bodiesPerPeriod.get(counter).getValuePerPeriod() >= workContentTrackerBean.getMinValue()) {
            bodiesPerPeriod.get(counter).subtractFromPeriodValue(workContentTrackerBean.getMinValue());
         }
      }
   }

   private DistributionItemTracker() {

   }
}
