package com.unifocus.watson.server.scheduler.engine.process.variable;

import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.PreScheduleParameters;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.variable.comparators.PreScheduledJobComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Scope("prototype")
public class PreScheduledJobProcess {

   @Autowired private VariableJobSchedulingProcess variableJobSchedulingProcess;

   public void generateSchedulesForJobs(ScheduleModel scheduleModel) {

      List<JobData> jobDataList = scheduleModel.getJobList().getPreScheduledJobs();

      combinePlannedShiftsForGroupedJobs(jobDataList);

      variableJobSchedulingProcess.generateSchedulesForJobs(scheduleModel, jobDataList);
   }

   private void combinePlannedShiftsForGroupedJobs(List<JobData> jobDataList) {

      Map<Integer, List<JobData>> groupedJobs = getGroupedJobs(jobDataList);

      for (List<JobData> jobDataListForGroup : groupedJobs.values()) {

         Collections.sort(jobDataListForGroup, new PreScheduledJobComparator());
      }

      for (List<JobData> groupedJobDataList : groupedJobs.values()) {

         JobData firstJobData = groupedJobDataList.get(0);

         for (int i = 1; i < groupedJobDataList.size(); i++) {

            JobData jobData = groupedJobDataList.get(i);

            firstJobData.getPlannedShifts().addAll(jobData.getPlannedShifts());

            jobData.getPlannedShifts().clear();
         }
      }
   }

   private Map<Integer, List<JobData>> getGroupedJobs(List<JobData> jobDataList) {

      Map<Integer, List<JobData>> groupedJobs = new HashMap<Integer, List<JobData>>();

      for (JobData jobData : jobDataList) {

         PreScheduleParameters preScheduleParameters = jobData.getPreScheduleParameters();

         int groupNo = preScheduleParameters.getGroupNo();

         if (groupNo > 0) {

            List<JobData> groupedJobDataList = groupedJobs.get(groupNo);

            if (groupedJobDataList == null) {
               groupedJobDataList = new ArrayList<JobData>();

               groupedJobs.put(groupNo, groupedJobDataList);
            }

            groupedJobDataList.add(jobData);
         }
      }

      return groupedJobs;
   }
}
