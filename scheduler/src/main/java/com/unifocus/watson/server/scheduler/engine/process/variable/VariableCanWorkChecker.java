package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.checkers.CanWorkChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class VariableCanWorkChecker {

   @Autowired
   private VariableCanWorkCheckerFactory variableCanWorkCheckerFactory;

   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel,
                                              EmployeeData employeeData,
                                              EmployeeShift employeeShift) {

      for (CanWorkChecker canWorkChecker : variableCanWorkCheckerFactory.getCanWorkCheckers()) {

         if (!canWorkChecker.canEmployeeWorkShift(scheduleModel, employeeData, employeeShift)) {

            return false;
         }
      }

      return true;
   }
}
