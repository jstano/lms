package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.common.enums.SchedulingMethod;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.variable.generators.VariableByEmployeeSetGenerator;
import com.unifocus.watson.server.scheduler.engine.process.variable.generators.VariableByJobScheduleOrderGenerator;
import com.unifocus.watson.server.scheduler.engine.process.variable.generators.VariableBySeniorityGenerator;
import com.unifocus.watson.server.scheduler.engine.process.variable.generators.VariableSchedulingGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Scope("prototype")
public class VariableJobSchedulingProcess {

   @Autowired private VariableByEmployeeSetGenerator variableByEmployeeSetProcess;
   @Autowired private VariableByJobScheduleOrderGenerator variableByJobScheduleOrderProcess;
   @Autowired private VariableBySeniorityGenerator variableBySeniorityProcess;

   private final Map<SchedulingMethod, VariableSchedulingGenerator> schedulingMethodMap = new HashMap<SchedulingMethod, VariableSchedulingGenerator>();

   protected void generateSchedulesForJobs(ScheduleModel scheduleModel, List<JobData> jobDataList) {

      for (JobData jobData : jobDataList) {

         Assignment job = jobData.getJob();

         scheduleModel.getProgress().setMessage(String.format("Scheduling variable employees for job '%s'", job.getFullName()));

         getSchedulingMethodMap().get(job.getSchedulingMethod()).generateSchedules(scheduleModel, jobData);
      }
   }

   private Map<SchedulingMethod, VariableSchedulingGenerator> getSchedulingMethodMap() {

      if (schedulingMethodMap.isEmpty()) {

         schedulingMethodMap.put(SchedulingMethod.BY_EMPLOYEE_SET, variableByEmployeeSetProcess);
         schedulingMethodMap.put(SchedulingMethod.BY_JOB_SCHEDULE_ORDER, variableByJobScheduleOrderProcess);
         schedulingMethodMap.put(SchedulingMethod.BY_SENIORITY, variableBySeniorityProcess);
      }

      return schedulingMethodMap;
   }
}
