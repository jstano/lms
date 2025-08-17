package com.unifocus.watson.server.scheduler.engine.process.variable.comparators;

import com.unifocus.watson.server.scheduler.engine.model.JobData;

import java.util.Comparator;

public class PreScheduledJobComparator implements Comparator<JobData> {

   @Override
   public int compare(JobData jobData1, JobData jobData2) {

      int preScheduleOrderNo1 = jobData1.getPreScheduleParameters().getOrderNo();
      int preScheduleOrderNo2 = jobData2.getPreScheduleParameters().getOrderNo();

      if (preScheduleOrderNo1 == preScheduleOrderNo2) {
         return jobData1.getJob().getFullName().compareToIgnoreCase(jobData2.getJob().getFullName());
      }

      return preScheduleOrderNo1 - preScheduleOrderNo2;
   }
}
