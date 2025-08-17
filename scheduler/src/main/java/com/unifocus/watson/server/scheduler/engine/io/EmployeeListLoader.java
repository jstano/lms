package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.common.enums.EmployeeCalculationMode;
import com.unifocus.watson.server.dao.EmployeeDAO;
import com.unifocus.watson.server.dao.SchedulesTimeCardDAO;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeList;
import com.unifocus.watson.server.scheduler.engine.model.JobList;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

@Component
@Scope("prototype")
public class EmployeeListLoader {

   @Autowired private EmployeeDAO employeeDAO;
   @Autowired private SchedulesTimeCardDAO schedulesTimeCardDAO;

   public EmployeeList load(ScheduleModel scheduleModel) {

      DateRange dateRange = scheduleModel.getDateRange();

      JobList jobList = scheduleModel.getJobList();

      List<Employee> employees = employeeDAO.getEmployeesActiveWithJobsDuringPeriod(dateRange, jobList.getJobIDs());

      return createEmployeeList(dateRange, schedulesTimeCardDAO.loadScheduleCalcDataset(dateRange, getEmpIDs(employees)));
   }

   private Set<Integer> getEmpIDs(List<Employee> employees) {

      Set<Integer> empIDs = new HashSet<Integer>();

      for (Employee employee : employees) {

         empIDs.add(employee.getID());
      }

      return empIDs;
   }

   private EmployeeList createEmployeeList(DateRange dateRange, Map<Integer, ScheduleCalcDataSet> scheduleDataSets) {

      // create the random generator with the same seed for each unique startDate in the dateRange
      Random randomGenerator = new Random(dateRange.getStartDate().toDateTimeAtStartOfDay().toDate().getTime());

      EmployeeList employeeList = new EmployeeList();

      for (ScheduleCalcDataSet dataSet : scheduleDataSets.values()) {

         dataSet.setCalculationMode(EmployeeCalculationMode.AUTO_SCHEDULE);
         dataSet.setDatasetStartDate(dateRange.getStartDate());

         employeeList.addEmployeeData(new EmployeeData(dataSet.getEmployee(),
                                                       dataSet,
                                                       randomGenerator.nextInt()));
      }

      return employeeList;
   }
}
