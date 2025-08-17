package com.stano.planner.engine.main.loader.laborstructure;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.repositories.ShiftRelatedStandardDAO;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BinaryOperator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.groupingBy;

@Component
public class ShiftRelatedStandardsLoader {

   @Autowired private ShiftRelatedStandardDAO shiftRelatedStandardDAO;

   private static final BiConsumer<Map<StandardSet, List<ShiftRelatedStandard>>, ShiftRelatedStandard> shiftRelatedAccumulator = (map, object) -> {
      List<ShiftRelatedStandard> shiftRelatedStandards = map.getOrDefault(object.getStandardSet(), new ArrayList<>());
      shiftRelatedStandards.add(object);
      map.put(object.getStandardSet(), shiftRelatedStandards);
   };

   private static final BinaryOperator<Map<StandardSet, List<ShiftRelatedStandard>>> shiftRelatedMerger = (map1, map2) ->
                                                                                                             Stream.concat(map1.entrySet().stream(),
                                                                                                                           map2.entrySet().stream())
                                                                                                                   .collect(Collectors.toMap(Map.Entry::getKey,
                                                                                                                                             Map.Entry::getValue,
                                                                                                                                             (list1, list2) -> Stream
                                                                                                                                                                  .of(
                                                                                                                                                                     list1,
                                                                                                                                                                     list2)
                                                                                                                                                                  .flatMap(
                                                                                                                                                                     list -> list
                                                                                                                                                                                .stream())
                                                                                                                                                                  .collect(
                                                                                                                                                                     Collectors
                                                                                                                                                                        .toList())));

   private static final Collector<ShiftRelatedStandard,
                                    Map<StandardSet, List<ShiftRelatedStandard>>,
                                    Map<StandardSet, List<ShiftRelatedStandard>>> shiftRelatedCustomToMap = Collector.of(HashMap::new,
                                                                                                                         shiftRelatedAccumulator,
                                                                                                                         shiftRelatedMerger);

   public Map<Assignment, Map<StandardSet, List<ShiftRelatedStandard>>> load(List<Integer> assignmentIds,
                                                                             List<Integer> standardSetIds) {

      List<ShiftRelatedStandard> shiftRelatedStandards = shiftRelatedStandardDAO.findByStandardSetIdsAndAssignmentIds(standardSetIds,
                                                                                                                      assignmentIds);

      shiftRelatedStandards.forEach(shiftRelatedStandard -> {
         Hibernate.initialize(shiftRelatedStandard);

         shiftRelatedStandard.getShiftRelatedRanges().forEach(shiftRelatedRange -> {
            Hibernate.initialize(shiftRelatedRange);
            shiftRelatedRange.getShiftRelatedStandardValues().forEach(Hibernate::initialize);
         });

         shiftRelatedStandard.getTaskStandardDetails().forEach(taskStandardDetail -> {
            Hibernate.initialize(taskStandardDetail);
            taskStandardDetail.getTaskStandardRanges().forEach(taskStandardRange -> {
               Hibernate.initialize(taskStandardRange);
               taskStandardRange.getTaskStandardFrequencies().forEach(Hibernate::initialize);
            });
         });
      });

      return shiftRelatedStandards.stream().collect(groupingBy(ShiftRelatedStandard::getAssignment, shiftRelatedCustomToMap));
   }

}
