package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.dao.DayOffPlanDAO;
import com.unifocus.watson.server.dao.EmployeeDAO;
import com.unifocus.watson.server.hibernate.entity.DayOffPlan;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.Property;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class DayOffPlanRotator {

   @Autowired private DayOffPlanDAO dayOffPlanDAO;
   @Autowired private EmployeeDAO employeeDAO;

   public void rotateDayOffPlans(ScheduleModel scheduleModel) {

      Property property = scheduleModel.getProperty();
      List<Employee> allEmployeesForProperty = employeeDAO.findAllForProperty(property);

      for (DayOffPlan dayOffPlan : dayOffPlanDAO.findAllForProperty(scheduleModel.getProperty())) {

         dayOffPlan.rotateEmployees(allEmployeesForProperty);
      }
   }
}
