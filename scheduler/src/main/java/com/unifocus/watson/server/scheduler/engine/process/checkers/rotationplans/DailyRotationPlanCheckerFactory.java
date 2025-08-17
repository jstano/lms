package com.unifocus.watson.server.scheduler.engine.process.checkers.rotationplans;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class DailyRotationPlanCheckerFactory {

   public DailyRotationPlanCheckerProcess getInstance(DailyRotationPlanCheckerContext dailyRotationPlanCheckerContext) {

      return new DailyRotationPlanCheckerProcess(dailyRotationPlanCheckerContext);
   }
}
