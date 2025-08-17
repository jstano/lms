package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.logging.EmployeeLogEntry;
import com.unifocus.watson.server.scheduler.engine.model.logging.PlannedShiftLog;
import com.unifocus.watson.server.scheduler.engine.model.logging.ScheduleLog;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.EmployeeFilter;
import org.apache.commons.lang.StringEscapeUtils;

import java.io.PrintWriter;
import java.util.Stack;

public class ScheduleLogWriter {

   public void outputHeader(PrintWriter printWriter) {

      printWriter.println("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
      printWriter.println("<scheduleLog>");
   }

   public void outputFooter(PrintWriter printWriter) {

      printWriter.println("</scheduleLog>");
   }

   public void outputScheduleLog(ScheduleLog scheduleLog, PrintWriter printWriter) {

      EmployeeFilter employeeFilter = scheduleLog.getEmployeeFilter();

      printWriter.println(String.format("   <employeeSet name=\"%s\">", escape(employeeFilter.getName())));

      for (PlannedShiftLog plannedShiftLog : scheduleLog.getPlannedShiftLogs()) {

         outputPlannedShiftLog(plannedShiftLog, printWriter);
      }

      printWriter.println("   </employeeSet>");
   }

   private void outputPlannedShiftLog(PlannedShiftLog plannedShiftLog, PrintWriter printWriter) {

      PlannedShift plannedShift = plannedShiftLog.getPlannedShift();

      if (plannedShift.getAssignment() != null) {

         printWriter.println(String.format("      <plannedShift id=\"%d\" date=\"%s\" startDateTime=\"%s\" endDateTime=\"%s\" job=\"%s\" assignment=\"%s\">",
                                           plannedShift.getID(),
                                           plannedShift.getShiftDate().toString("yyyy-MM-dd"),
                                           plannedShift.getStartDateTime().toString("yyyy-MM-dd HH:mm"),
                                           plannedShift.getEndDateTime().toString("yyyy-MM-dd HH:mm"),
                                           escape(plannedShift.getJob().getFullName()),
                                           escape(plannedShift.getAssignment().getFullName())));
      }
      else {

         printWriter.println(String.format("      <plannedShift id=\"%d\" date=\"%s\" startDateTime=\"%s\" endDateTime=\"%s\" job=\"%s\">",
                                           plannedShift.getID(),
                                           plannedShift.getShiftDate().toString("yyyy-MM-dd"),
                                           plannedShift.getStartDateTime().toString("yyyy-MM-dd HH:mm"),
                                           plannedShift.getEndDateTime().toString("yyyy-MM-dd HH:mm"),
                                           escape(plannedShift.getJob().getFullName())));
      }

      outputEmployeeStack(plannedShiftLog, printWriter);

      outputEmployeesWithConflicts(plannedShiftLog, printWriter);

      printWriter.println(String.format("      </plannedShift>"));
   }

   private void outputEmployeeStack(PlannedShiftLog plannedShiftLog, PrintWriter printWriter) {

      printWriter.println(String.format("         <rankedEmployees>"));

      Stack<EmployeeData> employeeDataStack = plannedShiftLog.getRankedEmployees().getEmployeeStack();

      if (!employeeDataStack.isEmpty()) {
         EmployeeData employeeData = employeeDataStack.pop();

         while (employeeData != null) {

            outputEmployee(employeeData, printWriter);

            employeeData = employeeDataStack.isEmpty() ? null : employeeDataStack.pop();
         }
      }

      printWriter.println(String.format("         </rankedEmployees>"));
   }

   private void outputEmployeesWithConflicts(PlannedShiftLog plannedShiftLog, PrintWriter printWriter) {

      printWriter.println(String.format("         <employeesWithConflicts>"));

      for (EmployeeLogEntry employeeLogEntry : plannedShiftLog.getEmployeesWithConflicts().getLogEntries()) {

         outputLogEntry(employeeLogEntry, printWriter);
      }

      printWriter.println(String.format("         </employeesWithConflicts>"));
   }

   private void outputLogEntry(EmployeeLogEntry employeeLogEntry, PrintWriter printWriter) {

      EmployeeData employeeData = employeeLogEntry.getEmployeeData();
      Employee employee = employeeData.getEmployee();

      printWriter.println(String.format("            <employee empNo=\"%s\" name=\"%s\" notes=\"%s\"/>",
                                        escape(employee.getEmpID()),
                                        escape(employee.getName()),
                                        escape(employeeLogEntry.getNotes())));

   }

   private void outputEmployee(EmployeeData employeeData, PrintWriter printWriter) {

      Employee employee = employeeData.getEmployee();

      printWriter.println(String.format("            <employee empNo=\"%s\" name=\"%s\"/>",
                                        escape(employee.getEmpID()),
                                        escape(employee.getName())));

   }

   private String escape(String text) {

      return StringEscapeUtils.escapeXml(text);
   }
}
