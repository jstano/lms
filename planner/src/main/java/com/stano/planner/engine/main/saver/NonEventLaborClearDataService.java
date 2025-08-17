package com.stano.planner.engine.main.saver;

import com.stano.planner.engine.entities.EmployeeShift;
import com.stano.planner.engine.entities.EmployeeShiftRequest;
import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.PlannedShiftAudit;
import com.stano.planner.engine.entities.ShiftType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.EmployeeShiftDAO;
import com.stano.planner.engine.repositories.EmployeeShiftRequestDAO;
import com.stano.planner.engine.repositories.PlannedShiftAuditDAO;
import com.stano.planner.engine.repositories.PlannedShiftDAO;
import com.stano.planner.engine.repositories.WorkContentDAO;
import com.stano.planner.engine.repositories.WorkContentLogDAO;
import com.stano.planner.util.Progress;
import com.unifocus.framework.daterange.DateRange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class NonEventLaborClearDataService {

   @Autowired private WorkContentDAO workContentDAO;
   @Autowired private PlannedShiftDAO plannedShiftDAO;
   @Autowired private EmployeeShiftDAO employeeShiftDAO;
   @Autowired private EmployeeShiftRequestDAO employeeShiftRequestDAO;
   @Autowired private WorkContentLogDAO workContentLogDAO;
   @Autowired private PlannedShiftAuditDAO plannedShiftAuditDAO;

   public void clearData(PlannerModel plannerModel, Collection<Integer> jobIDs) {

      Progress progress = plannerModel.getProgress();

      List<PlanType> planTypes = plannerModel.getPlanTypes();
      DateRange dateRange = plannerModel.getDates();
      Map<PlannedShift, EmployeeShift> clearedOpenShiftMap = new HashMap<>();

      if (plannerModel.isClearSchedules() && planTypes.contains(PlanType.FORECAST)) {

         if (plannerModel.isAuditSystemPlannedShifts()) {
            List<EmployeeShift> scheduledShifts = employeeShiftDAO.getEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, ShiftType.SCHEDULE);
            clearedOpenShiftMap.putAll(scheduledShifts.stream()
                                                      .filter(it -> it.getPlannedShift() != null && it.getPlannedShift().getShiftType() == PlanType.FORECAST)
                                                      .collect(Collectors.toMap(EmployeeShift::getPlannedShift, Function.identity())));
            employeeShiftDAO.bulkDelete(scheduledShifts);
            progress.ping();

            employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, ShiftType.GENERATED);
            progress.ping();
         }
         else {
            employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, ShiftType.SCHEDULE);
            progress.ping();
            employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, ShiftType.GENERATED);
            progress.ping();
         }
      }

      plannerModel.clearJobLaborDataForJobsAndDates();
      progress.ping();

      workContentDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);
      progress.ping();

      workContentLogDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);
      progress.ping();

      int propertyID = plannerModel.getProperty().getId();
      List<PlannedShift> plannedShiftsToClear = new ArrayList<>();
      if (plannerModel.isClearSchedules()) {
         plannedShiftsToClear.addAll(plannedShiftDAO.getAllUnscheduledForJobsAndGeneratedFromDates(propertyID, jobIDs, dateRange, planTypes));
      }
      else {
         plannedShiftsToClear.addAll(getPlannedShiftsWithoutPendingRequests(plannerModel, propertyID, jobIDs, dateRange, planTypes));
      }
      plannedShiftDAO.bulkDeleteByShiftID(plannedShiftsToClear.stream().map(PlannedShift::getId).collect(Collectors.toSet()));

      if (plannerModel.isAuditSystemPlannedShifts()) {
         auditClearedOpenShifts(plannerModel, plannedShiftsToClear, clearedOpenShiftMap);
      }
      progress.ping();
   }

   private List<PlannedShift> getPlannedShiftsWithoutPendingRequests(PlannerModel plannerModel,
                                                                     int propertyID,
                                                                     Collection<Integer> jobIDs,
                                                                     DateRange dateRange,
                                                                     List<PlanType> planTypes) {

      List<PlannedShift> unscheduledPlannedShifts = plannedShiftDAO.getAllUnscheduledForJobsAndGeneratedFromDates(propertyID,
                                                                                                                  jobIDs,
                                                                                                                  dateRange,
                                                                                                                  planTypes);
      Set<PlannedShift> shiftsWithPendingRequests = employeeShiftRequestDAO.getPendingRequestsForPlannedShifts(unscheduledPlannedShifts)
                                                                           .stream()
                                                                           .map(EmployeeShiftRequest::getPlannedShift)
                                                                           .collect(Collectors.toSet());
      setPlannedShiftsWithPendingRequestMap(jobIDs, shiftsWithPendingRequests, plannerModel);
      Set<Integer> shiftIdsWithPendingRequests = shiftsWithPendingRequests.stream()
                                                                          .map(PlannedShift::getId)
                                                                          .collect(Collectors.toSet());
      return unscheduledPlannedShifts.stream()
                                     .filter(it -> !shiftIdsWithPendingRequests.contains(it.getId()))
                                     .collect(Collectors.toList());
   }

   private void setPlannedShiftsWithPendingRequestMap(Collection<Integer> jobIDs,
                                                      Set<PlannedShift> shiftsWithPendingRequests,
                                                      PlannerModel plannerModel) {

      Map<Integer, List<PlannedShift>> plannedShiftJobMap = jobIDs.stream()
                                                                  .collect(Collectors.toMap(Function.identity(),
                                                                                            it -> shiftsWithPendingRequests.stream()
                                                                                                                           .filter(ps -> ps.getJob()
                                                                                                                                           .getId() == it)
                                                                                                                           .collect(Collectors.toList())));
      plannerModel.setPlannedShiftsWithPendingRequests(plannedShiftJobMap);
   }

   private void auditClearedOpenShifts(PlannerModel plannerModel, List<PlannedShift> clearedPlannedShifts, Map<PlannedShift, EmployeeShift> clearedOpenShiftMap) {

      List<PlannedShiftAudit> deleteAudits = clearedPlannedShifts.stream()
                                                                 .filter(it -> it.getShiftType() == PlanType.FORECAST)
                                                                 .map(it -> plannedShiftAuditDAO.createDeleteAudit(plannerModel.getProperty(),
                                                                                                                   it,
                                                                                                                   clearedOpenShiftMap.remove(it)))
                                                                 .collect(Collectors.toList());
      List<PlannedShiftAudit> modifyAudits = clearedOpenShiftMap.entrySet()
                                                                .stream()
                                                                .map(it -> plannedShiftAuditDAO.createModifyAudit(plannerModel.getProperty(),
                                                                                                                  it.getKey(),
                                                                                                                  it.getValue(),
                                                                                                                  it.getKey(),
                                                                                                                  null))
                                                                .collect(Collectors.toList());
      plannedShiftAuditDAO.saveAll(deleteAudits);
      plannedShiftAuditDAO.saveAll(modifyAudits);
   }
}
