package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.daterange.ArbitraryDateRange;
import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.labor.employee.EmployeeCertificationValidator;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeCertificationsChecker extends AbstractCanWorkChecker{

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift shift) {
      EmployeeCertificationValidator validator = new EmployeeCertificationValidator(employeeData.getEmployee());
      DateRange shiftDateRange = ArbitraryDateRange.of(shift.getStartDateTime().toLocalDate(), shift.getEndDateTime().toLocalDate());

      boolean canWork = !validator.isNotCertified(shift.getProperty(), shiftDateRange);
      if (!canWork) {
         setNotesForEmployee(scheduleModel,employeeData,"Employee is not certified");

      }
      return canWork;
   }
}
