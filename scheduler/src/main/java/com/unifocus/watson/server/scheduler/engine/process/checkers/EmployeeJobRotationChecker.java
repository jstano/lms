package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans.RotationPlanCheckerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeJobRotationChecker extends AbstractCanWorkChecker {

   @Autowired private RotationPlanCheckerFactory rotationPlanCheckerFactory;

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      RotationPlan rotationPlan = employeeShift.getJob().getJobRotationPlan();

      if (rotationPlan != null) {

         boolean canWork = rotationPlanCheckerFactory.getJobRotationPlanChecker(rotationPlan)
                                                     .canEmployeeWorkShift(employeeData, employeeShift, rotationPlan);

         if (!canWork) {
            setNotesForEmployee(scheduleModel, employeeData, "Planned shift conflicts with the job rotation plan rules");
         }

         return canWork;
      }

      return true;
   }

}
