package com.unifocus.watson.server.scheduler.engine.process.variable.generators;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.logging.PlannedShiftLog;
import com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters.PlannedShiftSorter;
import com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters.PlannedShiftSorterFactory;
import com.unifocus.watson.server.scheduler.engine.process.variable.PlannedShiftScheduler;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.ContractFTHomeJobOnlyEmployeeFilter;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.ContractFTSecondaryJobEmployeeFilter;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.ContractPTHomeJobOnlyEmployeeFilter;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.ContractPTSecondaryJobEmployeeFilter;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.EmployeeFilter;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.SalariedHomeJobOnlyEmployeeFilter;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.SalariedSecondaryJobEmployeeFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
public class VariableByEmployeeSetGenerator extends AbstractVariableSchedulingGenerator {

   @Autowired private PlannedShiftSorterFactory plannedShiftSorterFactory;
   @Autowired private PlannedShiftScheduler plannedShiftScheduler;

   @Autowired private SalariedHomeJobOnlyEmployeeFilter salariedHomeJobOnlyEmployeeFilter;
   @Autowired private ContractFTHomeJobOnlyEmployeeFilter contractFTHomeJobOnlyEmployeeFilter;
   @Autowired private ContractPTHomeJobOnlyEmployeeFilter contractPTHomeJobOnlyEmployeeFilter;

   @Autowired private SalariedSecondaryJobEmployeeFilter salariedSecondaryJobEmployeeFilter;
   @Autowired private ContractFTSecondaryJobEmployeeFilter contractFTSecondaryJobEmployeeFilter;
   @Autowired private ContractPTSecondaryJobEmployeeFilter contractPTSecondaryJobEmployeeFilter;

   public void generateSchedules(ScheduleModel scheduleModel, JobData jobData) {

      jobData.resetBalanceLevel();
      runPhases(scheduleModel, jobData);

      jobData.incrementBalanceLevel();
      runPhases(scheduleModel, jobData);
   }

   private void runPhases(ScheduleModel scheduleModel, JobData jobData) {

      for (EmployeeFilter employeeFilter : getEmployeeFilters()) {

         for (PlannedShift plannedShift : sortPlannedShifts(scheduleModel, jobData)) {

            if (jobData.willScheduledHoursExceedProjectedHours(plannedShift.getShiftDate(), plannedShift.getDuration())) {
               continue;
            }

            PlannedShiftLog plannedShiftLog = new PlannedShiftLog(plannedShift);

            scheduleModel.getJobScheduleLog(jobData).getScheduleLog(employeeFilter).addPlannedShiftLog(plannedShiftLog);

            scheduleModel.setCurrentPlannedShiftLog(plannedShiftLog);

            plannedShiftScheduler.schedulePlannedShift(scheduleModel, plannedShift, employeeFilter);
         }
      }
   }

   private List<EmployeeFilter> getEmployeeFilters() {

      List<EmployeeFilter> employeeFilters = new ArrayList<EmployeeFilter>();

      employeeFilters.add(salariedHomeJobOnlyEmployeeFilter);
      employeeFilters.add(contractFTHomeJobOnlyEmployeeFilter);
      employeeFilters.add(contractPTHomeJobOnlyEmployeeFilter);

      employeeFilters.add(salariedSecondaryJobEmployeeFilter);
      employeeFilters.add(contractFTSecondaryJobEmployeeFilter);
      employeeFilters.add(contractPTSecondaryJobEmployeeFilter);

      return employeeFilters;
   }

   private List<PlannedShift> sortPlannedShifts(ScheduleModel scheduleModel,
                                                JobData jobData) {

      PlannedShiftSorter plannedShiftSorter = plannedShiftSorterFactory.getPlannedShiftSorter(jobData);

      return plannedShiftSorter.sortPlannedShifts(scheduleModel, jobData);
   }
}
