package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
public class CascadePlannedShiftSorter extends PlannedShiftSorter {

   @Override
   protected Map<LocalDate, List<PlannedShift>> createPlannedShiftDateMap(ScheduleModel scheduleModel, JobData jobData)  {
      return jobData.getPlannedShifts()
                    .stream()
                    .filter(plannedShift -> scheduleModel.getDateRange().containsDate(plannedShift.getShiftDate()))
                    .collect(Collectors.groupingBy(PlannedShift::getShiftDate, TreeMap::new, Collectors.toList()));
   }

   @Override
   protected List<PlannedShift> flattenPlannedShiftDateMap(Map<LocalDate, List<PlannedShift>> plannedShiftDateMap)  {
      List<PlannedShift> plannedShifts = new ArrayList<>();
      while (hasMorePlannedShifts(plannedShiftDateMap)) {
         for (List<PlannedShift> plannedShiftsForDate : plannedShiftDateMap.values()) {
            if (!plannedShiftsForDate.isEmpty()) {
               plannedShifts.add(plannedShiftsForDate.remove(0));
            }
         }
      }
      return plannedShifts;
   }

   private boolean hasMorePlannedShifts(Map<LocalDate, List<PlannedShift>> plannedShiftDateMap) {
      return plannedShiftDateMap.values().stream().filter(list -> !list.isEmpty()).findFirst().isPresent();
   }
}
