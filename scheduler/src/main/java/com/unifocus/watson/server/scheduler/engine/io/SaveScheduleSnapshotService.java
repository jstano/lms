package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.common.enums.PlanType;
import com.unifocus.watson.common.enums.ShiftType;
import com.unifocus.watson.server.dao.EmployeeShiftDAO;
import com.unifocus.watson.server.dao.PlannedShiftDAO;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.scheduler.engine.misc.EmployeeShiftCloner;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
@Scope("prototype")
public class SaveScheduleSnapshotService {

   @Autowired
   private EmployeeShiftDAO employeeShiftDAO;

   @Autowired
   private PlannedShiftDAO plannedShiftDAO;

   @Autowired
   private EmployeeShiftCloner employeeShiftCloner;

   public void saveScheduleSnapshot(ScheduleModel scheduleModel) {

      deleteOldGeneratedSchedules(scheduleModel);

      copyScheduledShiftsToGeneratedShifts(scheduleModel);
   }

   private void deleteOldGeneratedSchedules(ScheduleModel scheduleModel) {

      Set<Integer> jobIDs = scheduleModel.getJobList().getJobIDs();

      employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, scheduleModel.getDateRange(), ShiftType.GENERATED);

      scheduleModel.getProgress().ping();

      plannedShiftDAO.bulkDeletePlannedShiftsForCurrentProperty(jobIDs, scheduleModel.getDateRange(), PlanType.GENERATED);
   }

   private void copyScheduledShiftsToGeneratedShifts(ScheduleModel scheduleModel) {

      Set<Integer> employeeIDs = scheduleModel.getEmployeeList().getEmployeeIDs();

      for (EmployeeShift employeeShift : loadScheduledShifts(employeeIDs, scheduleModel.getDateRange())) {

         EmployeeShift clonedEmployeeShift = cloneEmployeeShiftAsGenerated(employeeShift);

         plannedShiftDAO.save(clonedEmployeeShift.getPlannedShift());
         employeeShiftDAO.save(clonedEmployeeShift);

         scheduleModel.getProgress().ping();
      }
   }

   private List<EmployeeShift> loadScheduledShifts(Set<Integer> employeeIDs, DateRange dateRange) {

      return employeeShiftDAO.getEmployeeScheduleShiftsForPeriod(employeeIDs, dateRange);
   }

   private EmployeeShift cloneEmployeeShiftAsGenerated(EmployeeShift employeeShiftToClone) {

      EmployeeShift newEmployeeShift = employeeShiftCloner.cloneEmployeeShiftAsGenerated(employeeShiftToClone);

      newEmployeeShift.setShiftType(ShiftType.GENERATED);
      newEmployeeShift.getPlannedShift().setShiftType(PlanType.GENERATED);

      return newEmployeeShift;
   }
}
