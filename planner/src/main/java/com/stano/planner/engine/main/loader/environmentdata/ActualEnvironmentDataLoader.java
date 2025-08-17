package com.stano.planner.engine.main.loader.environmentdata;

import com.stano.planner.engine.entities.EnvStat;
import com.stano.planner.engine.entities.Environment;
import org.springframework.stereotype.Component;

@Component
public class ActualEnvironmentDataLoader extends AbstractEnvironmentDataLoader {
   @Override
   protected Environment getEnvironment(EnvStat envStat) {
      return envStat.getActualEnvironment();
   }
}
