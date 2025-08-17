package com.unifocus.watson.server.scheduler.engine.model.logging;

import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;

import java.util.Stack;

public class RankedEmployees {

   private final Stack<EmployeeData> employeeDataStack = new Stack<EmployeeData>();

   public void pushEmployee(EmployeeData employeeData) {

      employeeDataStack.push(employeeData);
   }

   public Stack<EmployeeData> getEmployeeStack() {

      return employeeDataStack;
   }
}
