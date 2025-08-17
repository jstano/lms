package com.stano.planner.engine.main.loader.laborstructure;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.repositories.AssignmentShiftDAO;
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
public class AssignmentShiftLoader {

   @Autowired private AssignmentShiftDAO assignmentShiftDAO;

   private static final BiConsumer<Map<StandardSet, List<AssignmentShift>>, AssignmentShift> accumulator = (map, object) -> {
      List<AssignmentShift> shifts = map.getOrDefault(object.getStandardSet(), new ArrayList<>());
      shifts.add(object);
      map.put(object.getStandardSet(), shifts);
   };

   private static final BinaryOperator<Map<StandardSet, List<AssignmentShift>>> merger = (map1, map2) ->
                                                                                            Stream.concat(map1.entrySet().stream(),
                                                                                                          map2.entrySet().stream())
                                                                                                  .collect(Collectors.toMap(Map.Entry::getKey,
                                                                                                                            Map.Entry::getValue,
                                                                                                                            (list1, list2) -> Stream.of(
                                                                                                                               list1,
                                                                                                                               list2)
                                                                                                                                                    .flatMap(
                                                                                                                                                       list -> list
                                                                                                                                                                  .stream()).collect(
                                                                                                                                                       Collectors
                                                                                                                                                          .toList())));

   private static final Collector<AssignmentShift,
                                    Map<StandardSet, List<AssignmentShift>>,
                                    Map<StandardSet, List<AssignmentShift>>> customToMap = Collector.of(HashMap::new,
                                                                                                        accumulator,
                                                                                                        merger);


   public Map<Assignment, Map<StandardSet, List<AssignmentShift>>> load(List<Integer> assignmentIds, List<Integer> standardSetIds) {

      List<AssignmentShift> shifts = assignmentShiftDAO.findByStandardSetIdsAndAssignmentIds(standardSetIds, assignmentIds);

      shifts.forEach(shift -> {
         Hibernate.initialize(shift);
         shift.getShiftDetails().forEach(Hibernate::initialize);
      });

      return shifts.stream().collect(groupingBy(AssignmentShift::getAssignment, customToMap));
   }
}
