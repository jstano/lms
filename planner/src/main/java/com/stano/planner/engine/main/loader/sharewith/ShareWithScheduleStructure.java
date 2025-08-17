package com.stano.planner.engine.main.loader.sharewith;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.ShareWithSchedule;
import com.unifocus.framework.datetimerange.DateTimeRange;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ShareWithScheduleStructure {
   private List<ShareWithSchedule> shareWithScheduleList = new ArrayList<ShareWithSchedule>();

   public List<ShareWithSchedule> getShareWithScheduleList() {
      return shareWithScheduleList;
   }

   public void remove(ShareWithSchedule shareWithSchedule) {
      // use this type of Iterator to avoid the Concurrent Modification Exception
      for (Iterator<ShareWithSchedule> iterator = shareWithScheduleList.iterator(); iterator.hasNext(); ) {
         ShareWithSchedule schedule = iterator.next();
         if (schedule.getId() == shareWithSchedule.getId()) {
            iterator.remove();
         }
      }
   }

   public List<ShareWithSchedule> get(Assignment job, Assignment assignment, DateTimeRange dateTimeRange) {
      List<ShareWithSchedule> matchingSchedules = new ArrayList<ShareWithSchedule>();
      List<ShareWithSchedule> filteredSchedules = filterByJobAndAssignment(job, assignment);

      for (ShareWithSchedule schedule : filteredSchedules) {
         DayOfWeek startDOW = dateTimeRange.getStartDateTime().getDayOfWeek();

         if ((schedule.getDayOfWeek() == startDOW)) {
            matchingSchedules.add(schedule);
         }
      }

      return matchingSchedules;
   }

   public ShareWithSchedule findFirstMatching(Assignment job, Assignment assignment, DateTimeRange dateTimeRange, LocalDateTime pointInTime) {
//      for (ShareWithSchedule schedule : get(job, assignment, dateTimeRange)) {
//         DateTimeRange scheduleDateTimeRange = schedule.toDateTimeRange(pointInTime.toLocalDate());
//         if (scheduleDateTimeRange.containsDateTimeInclusiveOfEndDateTime(pointInTime) && (scheduleDateTimeRange.getDuration().getMinutes() != 0)) {
//            return schedule;
//         }
//      }
      return null;
   }

   private List<ShareWithSchedule> filterByJobAndAssignment(Assignment job, Assignment assignment) {
      List<ShareWithSchedule> filteredSchedules = new ArrayList<ShareWithSchedule>();

      for (ShareWithSchedule schedule : shareWithScheduleList) {
         if (schedule.getJob().getId() == job.getId() || useAssignment(assignment, schedule)) {
            filteredSchedules.add(schedule);
         }
      }

      return filteredSchedules;
   }

   private boolean useAssignment(Assignment assignment, ShareWithSchedule shareWithSchedule) {
      if (assignment == null && shareWithSchedule.getAssignment() != null) {
         return false;
      }

      if (assignment != null && shareWithSchedule.getAssignment() == null) {
         return false;
      }

      return assignment.getId() == shareWithSchedule.getAssignment().getId();
   }
}
