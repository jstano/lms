package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.ResourceMgr;
import com.unifocus.tbx.core.progress.Progress;
import com.unifocus.watson.common.labor.planner.GenerateSchedulesParameters;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class ScheduleModelLoader {

   @Autowired private ScheduleModelCreator scheduleModelCreator;
   @Autowired private JobListLoader jobListLoader;
   @Autowired private PreScheduleJobLoader preScheduleJobLoader;
   @Autowired private EmployeeListLoader employeeListLoader;
   @Autowired private PlannedShiftLoader plannedShiftLoader;

   public ScheduleModel load(GenerateSchedulesParameters generateSchedulesParameters,
                             Progress progress) {

      ScheduleModel scheduleModel = scheduleModelCreator.createScheduleModel(generateSchedulesParameters,
                                                                             progress);

      loadJobs(generateSchedulesParameters, scheduleModel);

      loadPlannedShifts(scheduleModel);

      loadEmployees(scheduleModel);

      return scheduleModel;
   }

   private void loadJobs(GenerateSchedulesParameters generateSchedulesParameters,
                         ScheduleModel scheduleModel) {

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_loadingJobs"));

      scheduleModel.setJobList(jobListLoader.loadJobList(generateSchedulesParameters));

      preScheduleJobLoader.loadPreScheduledJobs(scheduleModel);
   }

   private void loadPlannedShifts(ScheduleModel scheduleModel) {

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_loadingPlannedShifts"));

      plannedShiftLoader.loadPlannedShifts(scheduleModel.getProperty().getID(), scheduleModel.getDateRange(), scheduleModel.getJobList());
   }

   private void loadEmployees(ScheduleModel scheduleModel) {

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_loadingEmployees"));

      scheduleModel.setEmployeeList(employeeListLoader.load(scheduleModel));
   }
}
