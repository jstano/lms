package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class StaffStandardsProcessor {

   @Autowired private PlannedShiftRecordCreator plannedShiftRecordCreator;
   @Autowired private StaffGenerator staffGenerator;

   public List<List<DistributionItem>> processStaffRelatedStandards(GeneratorParameters generatorParameters,
                                                                    List<DistributionItem> bodiesPerPeriod, KbiRelatedResults kbiRelatedResults) {

      List<List<DistributionItem>> distributorResults = new ArrayList<>();

      List<PlannedShift> tempPlannedShiftList = plannedShiftRecordCreator.createDoNotAttemptToMatchExisting(bodiesPerPeriod, generatorParameters);

      Optional<Integer> numberOfShifts = calculateNumberOfShifts(tempPlannedShiftList);
      if (numberOfShifts.isPresent()) {
         distributorResults.addAll(staffGenerator.handleStaffWork(generatorParameters, numberOfShifts.get(), kbiRelatedResults));
      }
      return distributorResults;
   }

   private Optional<Integer> calculateNumberOfShifts(List<PlannedShift> plannedShifts) {

      if (plannedShifts.isEmpty()) {
         return Optional.empty();
      }

      Map<PlanType, Integer> numberOfShiftsByType = plannedShifts.stream()
                                                                 .collect(Collectors.groupingBy(PlannedShift::getShiftType,
                                                                                                Collectors.collectingAndThen(Collectors.toList(),
                                                                                                                             Collection::size)));
      return numberOfShiftsByType.values().stream().max(Integer::compare);
   }
}
