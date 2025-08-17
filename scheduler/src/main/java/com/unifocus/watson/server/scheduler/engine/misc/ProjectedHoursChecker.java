package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class ProjectedHoursChecker {

   public boolean willScheduledHoursExceedProjectedHours(EmployeeShift employeeShift,
                                                         JobData jobData) {

      return willScheduledHoursExceedProjectedHours(jobData,
                                                    employeeShift.getShiftDate(),
                                                    employeeShift.getNetHours());
   }

   public boolean willScheduledHoursExceedProjectedHours(JobData jobData,
                                                         LocalDate shiftDate,
                                                         double hours) {

      return jobData.willScheduledHoursExceedProjectedHours(shiftDate, hours);
   }
}
