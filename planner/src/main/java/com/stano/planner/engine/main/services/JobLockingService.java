package com.stano.planner.engine.main.services;

//import com.unifocus.framework.spring_jdbc.sql.ConstructorRowMapper;
//import com.unifocus.framework.spring_jdbc.sql.Sql;
import com.stano.planner.engine.main.model.ProjectedHoursJobLock;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional(value = Transactional.TxType.REQUIRES_NEW)
@Component
public class JobLockingService {

//   private final Sql sql;

//   @Autowired
//   public JobLockingService(Sql sql) {
//
//      this.sql = sql;
//   }

   public UUID createLockRecords(int propertyId, Collection<Integer> jobIds, LocalDate periodStartDate, LocalDate periodEndDate) {

      UUID batchId = UUID.randomUUID();

      List<ProjectedHoursJobLock> jobLocksList = jobIds.stream()
                                                       .map(jobId -> new ProjectedHoursJobLock(batchId.toString(),
                                                                                               propertyId,
                                                                                               jobId,
                                                                                               periodStartDate,
                                                                                               periodEndDate))
                                                       .collect(Collectors.toList());

//      sql.batchUpdate(
//         "insert into ProjectedHoursJobLock(batchID, propertyID, jobID, periodStartDate, periodEndDate) values (:batchId, :propertyId, :jobId, :periodStartDate, :periodEndDate)",
//         jobLocksList);

      return batchId;
   }

   public void removeLockRecords(UUID batchId) {

//      sql.update("delete from ProjectedHoursJobLock where batchId = :batchId").setParameter("batchId", batchId.toString()).executeUpdate();
   }

   public List<ProjectedHoursJobLock> getJobLocksForJobIds(List<Integer> jobIds) {

      if (jobIds.isEmpty()) {
         return Collections.emptyList();
      }

      return Collections.emptyList();
//      return sql.query("select batchID, PropertyID, JobID, PeriodStartDate, PeriodEndDate from ProjectedHoursJobLock where JobId in (:jobIds)",
//                       ConstructorRowMapper.newInstance(ProjectedHoursJobLock.class))
//                .setParameter("jobIds", jobIds)
//                .getResultList();
   }

   public boolean isLocked(List<Integer> jobIds, List<LocalDate> dates) {

      List<ProjectedHoursJobLock> projectedHoursJobLocks = getJobLocksForJobIds(jobIds);
      return isAnyJobLocked(projectedHoursJobLocks, dates);
   }

   private boolean isAnyJobLocked(List<ProjectedHoursJobLock> locks, List<LocalDate> dates) {

      if (locks.isEmpty() || dates.isEmpty()) {
         return false;
      }
      return dates.stream().anyMatch(date -> locksIncludeDate(locks, date));

   }

   private boolean locksIncludeDate(List<ProjectedHoursJobLock> locks, LocalDate date) {

      return locks.stream().anyMatch(lock -> date.isAfter(lock.getPeriodStartDate().minusDays(1)) &&
                                             date.isBefore(lock.getPeriodEndDate().plusDays(1)));
   }
}
