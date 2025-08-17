package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.watson.common.enums.EmployeeType;
import com.unifocus.watson.server.dao.EmployeeRegularPeriodDAO;
import com.unifocus.watson.server.hibernate.entity.EmployeeRegularPeriod;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedules;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class RegularScheduleLoader {

   @Autowired
   private EmployeeRegularPeriodDAO employeeRegularPeriodDAO;

   public RegularSchedules loadRegularSchedules(ScheduleModel scheduleModel, EmployeeType employeeType) {

      List<EmployeeRegularPeriod> regularPeriods = employeeRegularPeriodDAO.findForJobsAndEmployeeType(scheduleModel.getJobList().getJobIDs(),
                                                                                                       employeeType);


      return new RegularSchedules(scheduleModel, regularPeriods);
   }
}
