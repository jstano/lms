package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans.RotationPlanCheckerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeAssignmentRotationChecker extends AbstractCanWorkChecker {

   @Autowired private RotationPlanCheckerFactory rotationPlanCheckerFactory;

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      RotationPlan rotationPlan = getRotationPlan(employeeShift.getAssignment());

      if (rotationPlan != null) {

         boolean canWork = rotationPlanCheckerFactory.getAssignmentRotationPlanChecker(rotationPlan)
                                                     .canEmployeeWorkShift(employeeData, employeeShift, rotationPlan);
         if (!canWork) {
            setNotesForEmployee(scheduleModel, employeeData, "Planned shift conflicts with the assignment rotation plan rules");
         }

         return canWork;
      }

      return true;
   }

   private RotationPlan getRotationPlan(Assignment assignment) {

      RotationPlan rotationPlan = null;

      while (rotationPlan == null && assignment != null) {

         rotationPlan = assignment.getRotationPlan();

         assignment = assignment.getParentAssignment();
      }

      return rotationPlan;
   }
}
