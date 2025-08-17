package com.stano.planner.engine.workcontent.utlities;

import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.AssignmentShiftDetail;
import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.Environments;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.main.PlannerModel;
import java.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class AssignmentShiftDetailService {

   // @Todo consider if we should be using a KBI
   public AssignmentShiftDetail getAssignmentShiftDetail(LocalDate date,
                                                         KBI kbi,
                                                         PlannerModel plannerModel,
                                                         AssignmentShift assignmentShift) {

      AssignmentShiftDetail assignmentShiftDetail = null;

      if (kbi != null) {
         Environment environment = plannerModel.getEnvironmentData().getEnvironmentForKBIAndDate(kbi, date);

         if (environment != null) {
            assignmentShiftDetail = getAssignmentShiftDetailForEnvironment(assignmentShift, environment);
         }
      }

      if (assignmentShiftDetail == null) {
         assignmentShiftDetail = getAssignmentShiftDetailForDate(plannerModel, assignmentShift, date);
      }

      return assignmentShiftDetail;
   }

   private AssignmentShiftDetail getAssignmentShiftDetailForDate(PlannerModel plannerModel,
                                                                 AssignmentShift assignmentShift,
                                                                 LocalDate date) {

      Environments environments = plannerModel.getEnvironments();
      Environment environment = environments.getEnvironmentForDate(date);

      return getAssignmentShiftDetailForEnvironment(assignmentShift, environment);
   }

   private AssignmentShiftDetail getAssignmentShiftDetailForEnvironment(AssignmentShift assignmentShift, Environment environment) {

      for (AssignmentShiftDetail detail : assignmentShift.getShiftDetails()) {
         if (detail.getEnvironment().getId() == environment.getId()) {
            return detail;
         }
      }

      return null;
   }
}
