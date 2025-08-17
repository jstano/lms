package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.ResourceMgr;
import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.server.dao.EmployeeShiftDAO;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.JobList;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.ShiftList;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Map;

@Component
@Scope("prototype")
public class SchedulePreparationService {

   @Autowired private EmployeeShiftDAO employeeShiftDAO;

   public void prepareShiftsForScheduling(ScheduleModel scheduleModel, boolean clearSchedules) {

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_preparingShiftsForScheduling"));

      ShiftList oldShiftList = scheduleModel.getOldShiftList();
      Map<PlannedShift, EmployeeShift> clearedEmployeeShiftsMap = scheduleModel.getClearedEmployeeShiftsMap();

      DateRange dateRange = scheduleModel.getDateRange();
      JobList jobList = scheduleModel.getJobList();

      for (EmployeeData employeeData : scheduleModel.getEmployeeList().getEmployeeDataList()) {

         for (Iterator<EmployeeShift> employeeShiftIterator = employeeData.getDataSet().getShifts().iterator(); employeeShiftIterator.hasNext(); ) {

            EmployeeShift employeeShift = employeeShiftIterator.next();

            JobData jobData = jobList.getJobData(employeeShift.getJob());

            if (jobData != null && dateRange.containsDate(employeeShift.getShiftDate())) {
               PlannedShift plannedShift = employeeShift.getPlannedShift();
               if (clearSchedules) {
                  if (plannedShift != null) {
                     clearedEmployeeShiftsMap.put(plannedShift, employeeShift);
                  }
                  removeEmployeeShift(oldShiftList, employeeShift);
                  employeeShiftIterator.remove();
               }
               else {
                  jobData.removePlannedShift(plannedShift);
               }
            }
         }
      }
   }

   private void removeEmployeeShift(ShiftList oldShiftList, EmployeeShift employeeShift) {

      oldShiftList.addEmployeeShift(employeeShift);
      employeeShift.setPlannedShift(null);

      employeeShiftDAO.evict(employeeShift);
   }
}
