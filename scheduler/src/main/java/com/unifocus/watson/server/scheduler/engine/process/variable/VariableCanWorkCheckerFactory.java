package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.server.scheduler.engine.misc.AbstractCanWorkCheckerFactory;
import com.unifocus.watson.server.scheduler.engine.process.checkers.CanWorkChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeAssignmentChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeAssignmentRotationChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeAvailabilityChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeAvailableHoursChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeCertificationsChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeDayOffRotationPlanChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeJobRotationChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeMinDaysOffChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeMinHoursOffChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeOvertimeChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeScheduleChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeTimeOffChecker;
import com.unifocus.watson.server.scheduler.engine.process.checkers.ScheduleRestrictionRuleChecker;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
public class VariableCanWorkCheckerFactory extends AbstractCanWorkCheckerFactory {

   @Override
   protected List<Class<? extends CanWorkChecker>> getCanWorkCheckerClasses() {

      List<Class<? extends CanWorkChecker>> canWorkCheckerClasses = new ArrayList<Class<? extends CanWorkChecker>>();

      canWorkCheckerClasses.add(EmployeeScheduleChecker.class);
      canWorkCheckerClasses.add(EmployeeAvailableHoursChecker.class);
      canWorkCheckerClasses.add(EmployeeTimeOffChecker.class);
      canWorkCheckerClasses.add(EmployeeAvailabilityChecker.class);
      canWorkCheckerClasses.add(EmployeeMinDaysOffChecker.class);
      canWorkCheckerClasses.add(EmployeeMinHoursOffChecker.class);
      canWorkCheckerClasses.add(EmployeeAssignmentChecker.class);
      canWorkCheckerClasses.add(EmployeeJobRotationChecker.class);
      canWorkCheckerClasses.add(EmployeeAssignmentRotationChecker.class);
      canWorkCheckerClasses.add(EmployeeDayOffRotationPlanChecker.class);
      canWorkCheckerClasses.add(EmployeeOvertimeChecker.class);
      canWorkCheckerClasses.add(ScheduleRestrictionRuleChecker.class);
      canWorkCheckerClasses.add(EmployeeCertificationsChecker.class);

      return canWorkCheckerClasses;
   }
}
