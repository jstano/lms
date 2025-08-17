package com.unifocus.watson.server.scheduler.engine;

import com.unifocus.tbx.core.progress.Progress;
import com.unifocus.watson.common.enums.ScheduleMode;
import com.unifocus.watson.common.labor.planner.GenerateSchedulesParameters;
import com.unifocus.watson.server.command.WatsonDataAccessCommand;
import com.unifocus.watson.server.scheduler.engine.io.SaveSchedulesService;
import com.unifocus.watson.server.scheduler.engine.io.ScheduleModelLoader;
import com.unifocus.watson.server.scheduler.engine.io.SchedulePreparationService;
import com.unifocus.watson.server.scheduler.engine.misc.DayOffPlanRotator;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.PermanentScheduleProcess;
import com.unifocus.watson.server.scheduler.engine.process.PreScheduleProcess;
import com.unifocus.watson.server.scheduler.engine.process.RegularScheduleProcess;
import com.unifocus.watson.server.scheduler.engine.process.VariableScheduleProcess;
import com.unifocus.watson.server.scheduler.engine.process.projectedhoursreducers.ProjectedHoursReducerFactory;
import com.unifocus.watson.server.scheduler.engine.process.schedulebalancers.EmployeeAvailableHoursBalancer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Scope("prototype")
@Transactional("watsonTX")
public class ScheduleEngine extends WatsonDataAccessCommand<Void> {

   @Autowired private ScheduleModelLoader scheduleModelLoader;
   @Autowired private DayOffPlanRotator dayOffPlanRotator;
   @Autowired private ProjectedHoursReducerFactory projectedHoursReducerFactory;
   @Autowired private EmployeeAvailableHoursBalancer employeeAvailableHoursBalancer;
   @Autowired private SchedulePreparationService schedulePreparationService;
   @Autowired private PreScheduleProcess preScheduleProcess;
   @Autowired private PermanentScheduleProcess permanentScheduleProcess;
   @Autowired private RegularScheduleProcess regularScheduleProcess;
   @Autowired private VariableScheduleProcess variableScheduleProcess;
   @Autowired private SaveSchedulesService saveSchedulesService;

   private GenerateSchedulesParameters scheduleGenerationParameters;
   private Progress progress;

   public ScheduleEngine() {}

   public ScheduleEngine(GenerateSchedulesParameters scheduleGenerationParameters, Progress progress) {
      this.scheduleGenerationParameters = scheduleGenerationParameters;
      this.progress = progress;
   }

   @Override
   public Void execute() {
      generateSchedules(scheduleGenerationParameters, progress);
      return null;
   }

   public void generateSchedules(GenerateSchedulesParameters generateSchedulesParameters,
                                 Progress progress) {

      ScheduleModel scheduleModel = scheduleModelLoader.load(generateSchedulesParameters,
                                                             progress);

      rotateDayOffPlans(scheduleModel, generateSchedulesParameters.isRotateDaysOff());

      adjustProjectedHoursForJobs(scheduleModel);

      computeBalanceFactorsForJobs(scheduleModel);

      prepareShiftsForScheduling(generateSchedulesParameters, scheduleModel);

      preScheduleEmployees(generateSchedulesParameters, scheduleModel);

      schedulePermanentEmployees(generateSchedulesParameters, scheduleModel);

      scheduleRegularEmployees(generateSchedulesParameters, scheduleModel);

      scheduleVariableEmployees(generateSchedulesParameters, scheduleModel);

      saveSchedules(scheduleModel);
   }

   private void rotateDayOffPlans(ScheduleModel scheduleModel, boolean rotateDaysOff) {

      if (rotateDaysOff) {
         dayOffPlanRotator.rotateDayOffPlans(scheduleModel);
      }
   }

   private void adjustProjectedHoursForJobs(ScheduleModel scheduleModel) {

      if (scheduleModel.getProperty().getScheduleMode() == ScheduleMode.WEEKLY) {

         for (JobData jobData : scheduleModel.getJobList().getAllJobs()) {

            projectedHoursReducerFactory.getProjectedHoursReducer(jobData).reduceProjectedHours(scheduleModel, jobData);
         }
      }
   }

   private void computeBalanceFactorsForJobs(ScheduleModel scheduleModel) {

      if (scheduleModel.getProperty().getScheduleMode() == ScheduleMode.WEEKLY) {

         for (JobData jobData : scheduleModel.getJobList().getAllJobs()) {

            if (jobData.getJob().isBalanceSchedules()) {

               employeeAvailableHoursBalancer.computeBalanceFactor(scheduleModel, jobData);
            }
         }
      }
   }

   private void prepareShiftsForScheduling(GenerateSchedulesParameters generateSchedulesParameters, ScheduleModel scheduleModel) {

      schedulePreparationService.prepareShiftsForScheduling(scheduleModel, generateSchedulesParameters.isClearSchedules());
   }

   private void preScheduleEmployees(GenerateSchedulesParameters generateSchedulesParameters, ScheduleModel scheduleModel) {

      if (generateSchedulesParameters.isGeneratePreSchedules()) {
         preScheduleProcess.preScheduleEmployees(scheduleModel);
      }
   }

   private void schedulePermanentEmployees(GenerateSchedulesParameters generateSchedulesParameters, ScheduleModel scheduleModel) {

      if (generateSchedulesParameters.isGeneratePermanentSchedules()) {
         permanentScheduleProcess.schedulePermanentEmployees(scheduleModel);
      }
   }

   private void scheduleRegularEmployees(GenerateSchedulesParameters generateSchedulesParameters, ScheduleModel scheduleModel) {

      if (generateSchedulesParameters.isGenerateRegularSchedules()) {
         regularScheduleProcess.scheduleRegularEmployees(scheduleModel);
      }
   }

   private void scheduleVariableEmployees(GenerateSchedulesParameters generateSchedulesParameters, ScheduleModel scheduleModel) {

      if (generateSchedulesParameters.isGenerateVariableSchedules()) {
         variableScheduleProcess.scheduleVariableEmployees(scheduleModel);
      }
   }

   private void saveSchedules(ScheduleModel scheduleModel) {

      saveSchedulesService.saveSchedules(scheduleModel);
   }
}
