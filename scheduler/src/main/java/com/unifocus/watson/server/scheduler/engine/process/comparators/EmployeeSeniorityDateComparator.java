package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.EmployeeShiftRequestDetail;

import java.util.Comparator;

public class EmployeeSeniorityDateComparator implements Comparator<EmployeeShiftRequestDetail> {

   public int compare(EmployeeShiftRequestDetail employeeShiftRequestDetail1, EmployeeShiftRequestDetail employeeShiftRequestDetail2) {
      return employeeShiftRequestDetail1.getTradeToEmployee().getSeniorityDate().compareTo(employeeShiftRequestDetail2.getTradeToEmployee().getSeniorityDate());
   }
}
