package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.watson.common.enums.ScheduleMode;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@Scope("prototype")
public class EmployeeAvailableHoursChecker extends AbstractCanWorkChecker {

   @Autowired private EmployeeMonthlyAvailableHoursChecker employeeMonthlyAvailableHoursChecker;
   @Autowired private EmployeeWeeklyAvailableHoursChecker employeeWeeklyAvailableHoursChecker;

   private final Map<ScheduleMode, CanWorkChecker> checkerMap = new HashMap<ScheduleMode, CanWorkChecker>();

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      ScheduleMode scheduleMode = scheduleModel.getProperty().getScheduleMode();

      boolean canWork = getCheckerMap().get(scheduleMode).canEmployeeWorkShift(scheduleModel, employeeData, employeeShift);

      if (!canWork) {
         setNotesForEmployee(scheduleModel, employeeData, "The planned shift will cause the employee to exceed their available hours");
      }

      return canWork;
   }

   private Map<ScheduleMode, CanWorkChecker> getCheckerMap() {

      if (checkerMap.isEmpty()) {

         checkerMap.put(ScheduleMode.MONTHLY, employeeMonthlyAvailableHoursChecker);
         checkerMap.put(ScheduleMode.WEEKLY, employeeWeeklyAvailableHoursChecker);
      }

      return checkerMap;
   }
}
