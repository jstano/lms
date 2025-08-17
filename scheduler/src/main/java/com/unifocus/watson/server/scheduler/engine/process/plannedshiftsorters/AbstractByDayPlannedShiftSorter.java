package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

public abstract class AbstractByDayPlannedShiftSorter extends PlannedShiftSorter {

   @Override
   protected Map<LocalDate, List<PlannedShift>> createPlannedShiftDateMap(ScheduleModel scheduleModel, JobData jobData) {
      Map<LocalDate, List<PlannedShift>> plannedShiftDateMap = jobData.getPlannedShifts()
                                                                      .stream()
                                                                      .collect(Collectors.groupingBy(PlannedShift::getShiftDate));

      return sortDates(scheduleModel, jobData).stream()
                                              .filter(plannedShiftDateMap::containsKey)
                                              .collect(Collectors.toMap(Function.identity(), plannedShiftDateMap::get, throwingMerger(), LinkedHashMap::new));
   }

   protected abstract List<LocalDate> sortDates(ScheduleModel scheduleModel, JobData jobData);

   @Override
   protected List<PlannedShift> flattenPlannedShiftDateMap(Map<LocalDate, List<PlannedShift>> plannedShiftDateMap) {
      return plannedShiftDateMap.values().stream().flatMap(List::stream).collect(Collectors.toList());
   }

   private static <T> BinaryOperator<T> throwingMerger() {
      return (u, v) -> {
         throw new IllegalStateException("Duplicate key found for Map merge");
      };
   }
}
