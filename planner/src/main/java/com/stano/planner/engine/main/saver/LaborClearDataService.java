package com.stano.planner.engine.main.saver;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.main.PlannerModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class LaborClearDataService implements ClearDataService {

   @Autowired private NonEventLaborClearDataService nonEventLaborClearDataService;

   @Override
   public void clearData(PlannerModel plannerModel) {

      List<Integer> allNonEventLaborJobsInList = plannerModel.getLaborStructure().getNonEventRelatedJobs(plannerModel.getStandardSet()).stream()
                                                             .map(Assignment::getId)
                                                             .collect(Collectors.toList());

      if (!allNonEventLaborJobsInList.isEmpty()) {
         nonEventLaborClearDataService.clearData(plannerModel, allNonEventLaborJobsInList);
      }
   }
}
