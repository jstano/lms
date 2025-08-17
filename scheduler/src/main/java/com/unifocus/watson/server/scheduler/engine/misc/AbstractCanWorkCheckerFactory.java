package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.scheduler.engine.process.checkers.CanWorkChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractCanWorkCheckerFactory {

   @Autowired
   protected ApplicationContext applicationContext;

   private final List<CanWorkChecker> canWorkCheckers = new ArrayList<CanWorkChecker>();

   public List<CanWorkChecker> getCanWorkCheckers() {

      if (canWorkCheckers.isEmpty()) {
         canWorkCheckers.addAll(initializeCanWorkCheckers(applicationContext));
      }

      return canWorkCheckers;
   }

   protected abstract List<Class<? extends CanWorkChecker>> getCanWorkCheckerClasses();

   private List<CanWorkChecker> initializeCanWorkCheckers(ApplicationContext applicationContext) {

      List<CanWorkChecker> canWorkCheckers = new ArrayList<CanWorkChecker>();

      for (Class<? extends CanWorkChecker> canWorkCheckerClass : getCanWorkCheckerClasses()) {

         canWorkCheckers.add(applicationContext.getBean(canWorkCheckerClass));
      }

      return canWorkCheckers;
   }
}
