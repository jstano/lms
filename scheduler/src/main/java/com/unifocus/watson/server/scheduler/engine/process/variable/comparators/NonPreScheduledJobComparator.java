package com.unifocus.watson.server.scheduler.engine.process.variable.comparators;

import com.unifocus.watson.server.scheduler.engine.model.JobData;

import java.util.Comparator;

public class NonPreScheduledJobComparator implements Comparator<JobData> {

   @Override
   public int compare(JobData jobData1, JobData jobData2) {

      return jobData1.getJob().getFullName().compareToIgnoreCase(jobData2.getJob().getFullName());
   }
}
