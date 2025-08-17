package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.process.variable.comparators.NonPreScheduledJobComparator;
import com.unifocus.watson.server.scheduler.engine.process.variable.comparators.PreScheduledJobComparator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class JobList {

   private final Map<Integer, JobData> jobDataMap = new HashMap<Integer, JobData>();

   public List<JobData> getAllJobs() {

      List<JobData> jobDataList = new ArrayList<JobData>(jobDataMap.values());

      Collections.sort(jobDataList, new Comparator<JobData>() {
         @Override
         public int compare(JobData jobData1, JobData jobData2) {

            return jobData1.getJob().getFullName().compareToIgnoreCase(jobData2.getJob().getFullName());
         }
      });

      return jobDataList;
   }

   public List<JobData> getNonPreScheduledJobs() {

      List<JobData> jobDataList = new ArrayList<JobData>();

      for (JobData jobData : jobDataMap.values()) {

         if (jobData.getPreScheduleParameters() == null) {
            jobDataList.add(jobData);
         }
      }

      Collections.sort(jobDataList, new NonPreScheduledJobComparator());

      return jobDataList;
   }

   public List<JobData> getPreScheduledJobs() {

      List<JobData> jobDataList = new ArrayList<JobData>();

      for (JobData jobData : jobDataMap.values()) {

         if (jobData.getPreScheduleParameters() != null) {
            jobDataList.add(jobData);
         }
      }

      Collections.sort(jobDataList, new PreScheduledJobComparator());

      return jobDataList;
   }

   public JobData getJobData(Assignment job) {

      return jobDataMap.get(job.getID());
   }

   public JobData getJobData(int jobID) {

      return jobDataMap.get(jobID);
   }

   public boolean containsJob(Assignment job) {

      return jobDataMap.containsKey(job.getID());
   }

   public void addJobData(JobData jobData) {

      jobDataMap.put(jobData.getJob().getID(), jobData);
   }

   public Set<Integer> getJobIDs() {

      return jobDataMap.keySet();
   }
}
