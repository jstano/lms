package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.common.labor.EmployeeShiftFlagConstants;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.misc.CalculateDataSet;
import com.unifocus.watson.server.scheduler.engine.misc.EmployeeShiftCreator;
import com.unifocus.watson.server.scheduler.engine.misc.ScheduleSaver;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.logging.EmployeeLogEntry;
import com.unifocus.watson.server.scheduler.engine.model.logging.PlannedShiftLog;
import com.unifocus.watson.server.scheduler.engine.process.checkers.EmployeeJobStatusChecker;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.EmployeeFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
public class PlannedShiftScheduler {

   @Autowired
   private ScheduleSaver scheduleSaver;
   @Autowired
   private VariableCanWorkChecker variableCanWorkChecker;
   @Autowired
   private VariableChecker variableChecker;
   @Autowired
   private EmployeeShiftCreator employeeShiftCreator;
   @Autowired
   private CalculateDataSet calculateDataSet;
   @Autowired
   private EmployeeJobStatusChecker employeeJobStatusChecker;

   public boolean schedulePlannedShift(ScheduleModel scheduleModel, PlannedShift plannedShift, EmployeeFilter employeeFilter) {

      PlannedShiftLog plannedShiftLog = scheduleModel.getCurrentPlannedShiftLog();

      EmployeeData bestEmployeeData = null;
      EmployeeShift bestEmployeeShift = null;

      for (EmployeeData employeeData : filterEmployees(scheduleModel, employeeFilter, plannedShift)) {

         EmployeeLogEntry employeeLogEntry = new EmployeeLogEntry(employeeData);
         plannedShiftLog.getEmployeesWithConflicts().addLogEntry(employeeLogEntry);

         EmployeeShift employeeShift = employeeShiftCreator.createShift(employeeData.getEmployee(),
                                                                        plannedShift,
                                                                        plannedShift.getJob().getProperty().getDefaultShiftCategory(),
                                                                        EmployeeShiftFlagConstants.VARIABLE_FLAG);

         calculateDataSet.storeOvertimeAddShiftAndCalculate(scheduleModel, employeeData, employeeShift);

         if (canScheduleEmployee(scheduleModel, employeeData, employeeShift)) {

            plannedShiftLog.getEmployeesWithConflicts().removeLogEntry(employeeLogEntry);

            if (bestEmployeeData == null || variableChecker.isEmployeeBetter(plannedShift, employeeData, bestEmployeeData)) {

               removeShiftAndReCalcForOldBestEmployee(bestEmployeeData, bestEmployeeShift);

               bestEmployeeData = employeeData;
               bestEmployeeShift = employeeShift;
            }
            else {
               calculateDataSet.removeShiftAndCalculate(employeeData, employeeShift);
            }

            plannedShiftLog.getRankedEmployees().pushEmployee(bestEmployeeData);
         }
         else {
            calculateDataSet.removeShiftAndCalculate(employeeData, employeeShift);
         }
      }

      if (bestEmployeeData != null && bestEmployeeShift != null) {

         scheduleSaver.saveSchedule(scheduleModel, bestEmployeeShift);

         return true;
      }

      return false;
   }

   private void removeShiftAndReCalcForOldBestEmployee(EmployeeData bestEmployeeData, EmployeeShift bestEmployeeShift) {

      if (bestEmployeeData != null) {
         calculateDataSet.removeShiftAndCalculate(bestEmployeeData, bestEmployeeShift);
      }
   }

   private List<EmployeeData> filterEmployees(ScheduleModel scheduleModel, EmployeeFilter employeeFilter, PlannedShift plannedShift) {

      List<EmployeeData> filteredEmployees = new ArrayList<EmployeeData>();

      for (EmployeeData employeeData : scheduleModel.getEmployeeList().getUnsortedEmployeeDataList()) {

         if (employeeActiveForPlan(employeeData, plannedShift) && employeeFilter.includeEmployee(scheduleModel, employeeData, plannedShift)) {

            filteredEmployees.add(employeeData);
         }
      }

      return filteredEmployees;
   }

   private boolean employeeActiveForPlan(EmployeeData employeeData, PlannedShift plannedShift) {

      return employeeJobStatusChecker.canEmployeeWorkJobOnDate(employeeData.getEmployee(), plannedShift.getJob(), plannedShift.getShiftDate());
   }

   private boolean canScheduleEmployee(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      return variableCanWorkChecker.canEmployeeWorkShift(scheduleModel, employeeData, employeeShift);
   }

}
