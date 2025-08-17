package com.unifocus.watson.server.scheduler.engine.process.variable.generators;

import com.unifocus.watson.server.hibernate.entity.Property;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.process.variable.VariableJobScheduler;
import org.springframework.beans.factory.annotation.Autowired;

public abstract class AbstractVariableSchedulingGenerator implements VariableSchedulingGenerator {

   @Autowired protected VariableJobScheduler variableJobScheduler;

   protected int getNumberJobLevels(ScheduleModel scheduleModel) {

      Property property = scheduleModel.getProperty();

      if (property.getMaxSchedulerPasses() > 0) {
         return property.getMaxSchedulerPasses();
      }

      return property.getMaxEmployeeSkills();
   }

   protected void performCleanupPasses(ScheduleModel scheduleModel, JobData jobData, int jobLevel) {

      if (jobData.getBalanceLevel() == 0) {

         int maxBalanceLevels = scheduleModel.getProperty().getMaxBalanceLevels();

         while (jobData.getBalanceLevel() < maxBalanceLevels) {

            variableJobScheduler.scheduleJob(scheduleModel, jobData, jobLevel);

            jobData.incrementBalanceLevel();
         }

         jobData.resetBalanceLevel();
      }
   }
}
