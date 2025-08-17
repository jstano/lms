package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class WeeklyRotationPlanCheckerFactory {

   public WeeklyRotationPlanCheckerProcess getInstance(WeeklyRotationPlanCheckerContext weeklyRotationPlanCheckerContext) {

      return new WeeklyRotationPlanCheckerProcess(weeklyRotationPlanCheckerContext);
   }
}
