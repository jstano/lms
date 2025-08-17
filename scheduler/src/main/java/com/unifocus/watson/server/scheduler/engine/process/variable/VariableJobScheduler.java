package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.logging.PlannedShiftLog;
import com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters.PlannedShiftSorter;
import com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters.PlannedShiftSorterFactory;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.JobLevelEmployeeFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class VariableJobScheduler {

   @Autowired private PlannedShiftSorterFactory plannedShiftSorterFactory;
   @Autowired private PlannedShiftScheduler plannedShiftScheduler;

   public void scheduleJob(ScheduleModel scheduleModel, JobData jobData, int jobLevel) {

      JobLevelEmployeeFilter jobLevelEmployeeFilter = new JobLevelEmployeeFilter(jobLevel);

      for (PlannedShift plannedShift : sortPlannedShifts(scheduleModel, jobData)) {

         if (jobData.willScheduledHoursExceedProjectedHours(plannedShift.getShiftDate(), plannedShift.getDuration())) {
            continue;
         }

         PlannedShiftLog plannedShiftLog = new PlannedShiftLog(plannedShift);

         scheduleModel.getJobScheduleLog(jobData).getScheduleLog(jobLevelEmployeeFilter).addPlannedShiftLog(plannedShiftLog);

         scheduleModel.setCurrentPlannedShiftLog(plannedShiftLog);

         plannedShiftScheduler.schedulePlannedShift(scheduleModel, plannedShift, jobLevelEmployeeFilter);
      }
   }

   private List<PlannedShift> sortPlannedShifts(ScheduleModel scheduleModel,
                                                JobData jobData) {

      PlannedShiftSorter plannedShiftSorter = plannedShiftSorterFactory.getPlannedShiftSorter(jobData);

      return plannedShiftSorter.sortPlannedShifts(scheduleModel, jobData);
   }
}
