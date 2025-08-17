package com.stano.planner.engine.workcontent.utlities;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.TaskStandardDetail;
import com.stano.planner.engine.entities.TaskStandardFrequency;
import com.stano.planner.engine.entities.TaskStandardRange;
import com.stano.planner.engine.main.PlannerModel;
import java.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class ShiftRelatedStandardTaskDetailFilter {

   public TaskStandardDetail getTaskStandardDetail(int kbiValue,
                                                   PlannerModel plannerModel,
                                                   LocalDate date,
                                                   ShiftRelatedStandard shiftRelatedStandard) {

      TaskStandardDetail taskStandardDetail = null;

      Environment environment = plannerModel.getEnvironmentData().getEnvironmentForKBIAndDate(shiftRelatedStandard.getKbi(), date);

      if (environment != null) {
         taskStandardDetail = findTaskStandardDetail(shiftRelatedStandard, environment, kbiValue);
      }

      if (taskStandardDetail == null) {
         environment = plannerModel.getEnvironments().getEnvironmentForDate(date);

         taskStandardDetail = findTaskStandardDetail(shiftRelatedStandard, environment, kbiValue);
      }

      return taskStandardDetail;
   }

   private TaskStandardDetail findTaskStandardDetail(ShiftRelatedStandard shiftRelatedStandard, Environment environment, int kbiValue) {

      for (TaskStandardDetail taskStandardDetail : shiftRelatedStandard.getTaskStandardDetails()) {
         for (TaskStandardRange taskStandardRange : taskStandardDetail.getTaskStandardRanges()) {
            if (taskStandardRange.containsValue(kbiValue)) {
               for (TaskStandardFrequency taskStandardFrequency : taskStandardRange.getTaskStandardFrequencies()) {
                  if (taskStandardFrequency.getEnvironment().getId() == environment.getId()) {
                     return taskStandardDetail;
                  }
               }
            }
         }
      }

      return null;
   }
}
