package com.stano.planner.engine.workcontent.utlities;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.KbiId;
import com.stano.planner.engine.entities.PeriodLength;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class DynamicSpreadProvider {

   private final Map<KbiId, Map<LocalDate, List<Integer>>> dynamicSpreadValuesByKbiIdAndDate;

   public DynamicSpreadProvider(Map<KbiId, Map<LocalDate, List<Integer>>> dynamicSpreadValuesByKbiIdAndDate) {

      this.dynamicSpreadValuesByKbiIdAndDate = dynamicSpreadValuesByKbiIdAndDate;
   }

   public DynamicSpreadService getService(KBI kbi,
                                          DateTimeRangeWithPeriodLength shiftDTRangeWithPeriodLength) {

      List<Integer> dynamicSpreadValues = null;
      Map<LocalDate, List<Integer>> dynamicSpreadValuesByDate = dynamicSpreadValuesByKbiIdAndDate.get(kbi.id());
      if (dynamicSpreadValuesByDate != null) {
         dynamicSpreadValues = getDynamicSpreadValues(dynamicSpreadValuesByDate, shiftDTRangeWithPeriodLength);
      }

      if (dynamicSpreadValues == null) {
         dynamicSpreadValues = buildEmptyArray(shiftDTRangeWithPeriodLength.getNumberOfPeriodsInShift());
      }
      return new DynamicSpreadService(kbi, shiftDTRangeWithPeriodLength, dynamicSpreadValues);
   }

   private List<Integer> getDynamicSpreadValues(Map<LocalDate, List<Integer>> dynamicSpreadValuesByDate,
                                                DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      LocalDate startDate = dateTimeRangeWithPeriodLength.getDateTimeRange().getStartDateTime().toLocalDate();
      LocalDate endDate = dateTimeRangeWithPeriodLength.getDateTimeRange().getEndDateTime().toLocalDate();
      if (noDataExistsForRequiredDates(dynamicSpreadValuesByDate, startDate, endDate)) {
         return null;
      }

      List<Integer> summarizedDynamicSpreads = new ArrayList<>();
      List<Integer> rawDynamicSpreadValues = buildRawDynamicData(dynamicSpreadValuesByDate, startDate, endDate);
      int dynamicSpreadPeriodsPerStandardPeriod = dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes() / PeriodLength.FIVE.getMinutesPerPeriod();
      int startIndexOfRawDynamicSpreads = dateTimeRangeWithPeriodLength.getStartIndex() * dynamicSpreadPeriodsPerStandardPeriod;
      int numberOStandardPeriodsInShift = dateTimeRangeWithPeriodLength.getNumberOfPeriodsInShift();

      for (int i = 0; i < numberOStandardPeriodsInShift; i++) {
         summarizedDynamicSpreads.add(accumulateRawDynamicSpread(startIndexOfRawDynamicSpreads + (i * dynamicSpreadPeriodsPerStandardPeriod),
                                                                 dynamicSpreadPeriodsPerStandardPeriod,
                                                                 rawDynamicSpreadValues));
      }
      return summarizedDynamicSpreads;
   }

   private boolean noDataExistsForRequiredDates(Map<LocalDate, List<Integer>> dynamicSpreadValuesByDate,
                                                LocalDate startDate,
                                                LocalDate endDate) {

      return endDate.equals(startDate) ? dynamicSpreadValuesByDate.get(startDate) == null :
             dynamicSpreadValuesByDate.get(startDate) == null && dynamicSpreadValuesByDate.get(endDate) == null;
   }

   private List<Integer> buildEmptyArray(int numberOfElementsRequired) {

      return IntStream.range(0, numberOfElementsRequired)
                      .mapToObj(i -> 0)
                      .collect(Collectors.toList());

   }

   private List<Integer> buildRawDynamicData(Map<LocalDate, List<Integer>> dynamicSpreadValuesByDate,
                                             LocalDate startDate,
                                             LocalDate endDate) {

      List<Integer> rawDynamicSpreadValues;
      if (dynamicSpreadValuesByDate.get(startDate) != null) {
         rawDynamicSpreadValues = dynamicSpreadValuesByDate.get(startDate);
      }
      else {
         rawDynamicSpreadValues = buildEmptyArray(PeriodLength.FIVE.getPeriodsPerDay());
      }

      if (endDate.isAfter(startDate)) {
         if (dynamicSpreadValuesByDate.get(endDate) != null) {
            rawDynamicSpreadValues.addAll(dynamicSpreadValuesByDate.get(startDate.plusDays(1)));
         }
         else {
            rawDynamicSpreadValues.addAll(buildEmptyArray(PeriodLength.FIVE.getPeriodsPerDay()));
         }
      }
      return rawDynamicSpreadValues;
   }

   private int accumulateRawDynamicSpread(int startIndexOfRawDynamicSpreads,
                                          int dynamicSpreadPeriodsPerStandardPeriod,
                                          List<Integer> rawDynamicSpreadValues) {

      int accum = 0;
      for (int i = 0; i < dynamicSpreadPeriodsPerStandardPeriod; i++) {
         accum += rawDynamicSpreadValues.get(startIndexOfRawDynamicSpreads + i);
      }
      return accum;
   }
}
