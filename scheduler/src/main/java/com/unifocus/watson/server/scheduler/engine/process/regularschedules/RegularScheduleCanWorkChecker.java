package com.unifocus.watson.server.scheduler.engine.process.regularschedules;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.checkers.CanWorkChecker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class RegularScheduleCanWorkChecker {

   @Autowired
   private RegularScheduleCanWorkCheckerFactory regularScheduleCanWorkCheckerFactory;

   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel,
                                       EmployeeShift employeeShift) {

      EmployeeData employeeData = scheduleModel.getEmployeeList().getEmployeeData(employeeShift.getEmployee());

      for (CanWorkChecker canWorkChecker : regularScheduleCanWorkCheckerFactory.getCanWorkCheckers()) {

         if (!canWorkChecker.canEmployeeWorkShift(scheduleModel, employeeData, employeeShift)) {

            return false;
         }
      }

      return true;
   }
}
