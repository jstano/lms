package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class EmployeeDataServices {

   public double sumEmployeeAvailableHours(List<EmployeeData> employeeDataList) {

      double availableHours = 0.0;

      for (EmployeeData employeeData : employeeDataList) {

         Employee employee = employeeData.getEmployee();
         Double hoursAvailable = employee.getHoursAvailable();

         if (hoursAvailable == null) {
            hoursAvailable = employee.getWorkClass().getHoursAvailable();
         }

         availableHours += hoursAvailable;
      }

      return availableHours;
   }
}
