package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import org.joda.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class EmployeeList {

   private final Map<Integer, EmployeeData> employeeDataMap = new HashMap<Integer, EmployeeData>();

   public EmployeeData getEmployeeData(Employee employee) {

      return employeeDataMap.get(employee.getID());
   }

   public void addEmployeeData(EmployeeData employeeData) {

      employeeDataMap.put(employeeData.getEmployee().getID(), employeeData);
   }

   public List<EmployeeData> getEmployeeDataList() {

      List<EmployeeData> employeeDataList = new ArrayList<EmployeeData>(employeeDataMap.values());

      Collections.sort(employeeDataList, new Comparator<EmployeeData>() {
         @Override
         public int compare(EmployeeData employeeData1, EmployeeData employeeData2) {

            return employeeData1.getEmployee().getName().compareToIgnoreCase(employeeData2.getEmployee().getName());
         }
      });

      return employeeDataList;
   }

   public List<EmployeeData> getUnsortedEmployeeDataList() {
      return new ArrayList<EmployeeData>(employeeDataMap.values());
   }

   public List<Employee> getEmployees() {

      List<Employee> employees = new ArrayList<Employee>();

      for (EmployeeData employeeData : employeeDataMap.values()) {

         employees.add(employeeData.getEmployee());
      }

      return employees;
   }

   public Set<Integer> getEmployeeIDs() {

      return employeeDataMap.keySet();
   }

   public List<EmployeeData> getEmployeesWithJob(Assignment job, LocalDate date) {

      List<EmployeeData> employeesWithJob = new ArrayList<EmployeeData>();

      for (EmployeeData employeeData : employeeDataMap.values()) {

         if (employeeData.hasJobAtAnyLevel(job, date)) {
            employeesWithJob.add(employeeData);
         }
      }

      return employeesWithJob;
   }
}
