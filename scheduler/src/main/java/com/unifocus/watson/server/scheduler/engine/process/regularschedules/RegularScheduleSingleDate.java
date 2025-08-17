package com.unifocus.watson.server.scheduler.engine.process.regularschedules;

import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.scheduler.engine.misc.ProjectedHoursChecker;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedule;
import com.unifocus.watson.server.scheduler.engine.model.RegularSchedules;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Scope("prototype")
public class RegularScheduleSingleDate {

   @Autowired
   private RegularScheduleSingleShift regularScheduleSingleShift;

   @Autowired
   private ProjectedHoursChecker projectedHoursChecker;

   public void scheduleDate(ScheduleModel scheduleModel,
                            RegularSchedules regularSchedules,
                            JobData jobData,
                            LocalDate shiftDate) {

      List<RegularSchedule> regularSchedulesForJobAndDate = regularSchedules.getRegularSchedulesForJobAndDate(jobData, shiftDate);

      for (RegularSchedule regularSchedule : regularSchedulesForJobAndDate) {

         if (!willScheduledHoursExceedProjectedHours(regularSchedule,
                                                     jobData,
                                                     shiftDate)) {

            regularScheduleSingleShift.scheduleRegularShift(scheduleModel,
                                                            regularSchedule,
                                                            shiftDate);
         }

         // stop scheduling regular schedules if we've exceeded the projected hours for the day
         if (hasExceededProjectedHours(regularSchedule, jobData, shiftDate)) {
            return;
         }
      }
   }

   private boolean willScheduledHoursExceedProjectedHours(RegularSchedule regularSchedule,
                                                          JobData jobData,
                                                          LocalDate shiftDate) {

      Employee employee = regularSchedule.getEmployee();
      double hours = regularSchedule.getDuration();

      if (employee.isPermanent()) {
         return false;
      }

      return projectedHoursChecker.willScheduledHoursExceedProjectedHours(jobData,
                                                                          shiftDate,
                                                                          hours);
   }

   private boolean hasExceededProjectedHours(RegularSchedule regularSchedule,
                                             JobData jobData,
                                             LocalDate shiftDate) {

      if (regularSchedule.getEmployee().isPermanent()) {
         return false;
      }

      return jobData.hasExceededProjectedHours(shiftDate);
   }
}
