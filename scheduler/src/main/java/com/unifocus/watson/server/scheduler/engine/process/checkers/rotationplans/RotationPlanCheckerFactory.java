package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import com.unifocus.watson.server.hibernate.entity.RotationPlan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class RotationPlanCheckerFactory {

   @Autowired private DailyJobRotationPlanChecker dailyJobRotationPlanChecker;
   @Autowired private WeeklyJobRotationPlanChecker weeklyJobRotationPlanChecker;
   @Autowired private DailyAssignmentRotationPlanChecker dailyAssignmentRotationPlanChecker;
   @Autowired private WeeklyAssignmentRotationPlanChecker weeklyAssignmentRotationPlanChecker;

   public RotationPlanChecker getJobRotationPlanChecker(RotationPlan rotationPlan) {

      if (rotationPlan.isRotateEveryDay()) {
         return dailyJobRotationPlanChecker;
      }

      return weeklyJobRotationPlanChecker;
   }

   public RotationPlanChecker getAssignmentRotationPlanChecker(RotationPlan rotationPlan) {

      if (rotationPlan.isRotateEveryDay()) {
         return dailyAssignmentRotationPlanChecker;
      }

      return weeklyAssignmentRotationPlanChecker;
   }
}
