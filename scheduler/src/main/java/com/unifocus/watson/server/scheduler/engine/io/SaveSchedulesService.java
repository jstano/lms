package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.rms.employeealerts.port_api_java.EmployeeAlertAPIJava;
import com.unifocus.rms.property.services_api.PropertyDataKeyService;
import com.unifocus.tbx.core.ResourceMgr;
import com.unifocus.watson.common.enums.PropertyDataKey;
import com.unifocus.watson.server.dao.EmployeeShiftDAO;
import com.unifocus.watson.server.dao.PlannedShiftAuditDAO;
import com.unifocus.watson.server.dao.PlannedShiftDAO;
import com.unifocus.watson.server.dao.SchedulingShiftAuditDAO;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.PlannedShiftAudit;
import com.unifocus.watson.server.hibernate.entity.SchedulingShiftAudit;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.labor.calcshift.SchedulesTimeCardCalculator;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeList;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.ShiftList;
import org.hibernate.FlushMode;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
public class SaveSchedulesService {

   @Autowired
   private PlannedShiftDAO plannedShiftDAO;
   @Autowired
   private EmployeeShiftDAO employeeShiftDAO;
   @Autowired
   private SaveScheduleSnapshotService saveScheduleSnapshotService;
   @Autowired
   private CancelShiftRequestsService cancelShiftRequestsService;
   @Autowired
   private SaveScheduleLogService saveScheduleLogService;
   @Autowired
   private SchedulesTimeCardCalculator schedulesTimeCardCalculator;
   @Autowired
   private EmployeeAlertAPIJava employeeAlertAPI;
   @Autowired
   private ApplicationContext applicationContext;
   @Autowired
   private SchedulingShiftAuditDAO schedulingShiftAuditDAO;
   @Autowired
   private PropertyDataKeyService propertyDataKeyService;
   @Autowired
   private PlannedShiftAuditDAO plannedShiftAuditDAO;

   public void saveSchedules(ScheduleModel scheduleModel) {
      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_savingSchedules"));
      boolean systemScheduleAuditEnabled = propertyDataKeyService.enabledBooleanKeyForPropertyWithTag(scheduleModel.getProperty().getID(), PropertyDataKey.systemScheduleAudit);
      boolean systemPlannedShiftAuditEnabled = propertyDataKeyService.enabledBooleanKeyForPropertyWithTag(scheduleModel.getProperty().getID(), PropertyDataKey.systemPlannedShiftAudit);

      deletePriorSchedules(scheduleModel, systemScheduleAuditEnabled);

      saveNewSchedules(scheduleModel);

      auditChanges(scheduleModel, systemScheduleAuditEnabled, systemPlannedShiftAuditEnabled);
      clearOldShiftList(scheduleModel);

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_runningWorkRules"));

      recalculateDataSets(scheduleModel);

      cancelShiftRequestsService.cancelShiftRequests(scheduleModel);

      saveScheduleLogService.saveScheduleLogs(scheduleModel);

      scheduleModel.getProgress().setMessage(ResourceMgr.lookup("res_creatingScheduleSnapshot"));

      saveScheduleSnapshotService.saveScheduleSnapshot(scheduleModel);
   }

   private void recalculateDataSets(ScheduleModel scheduleModel) {

      FlushMode oldFlushMode;

      SessionFactory factory = (SessionFactory)applicationContext.getBean("watsonSessionFactory");
      oldFlushMode = factory.getCurrentSession().getFlushMode();
      factory.getCurrentSession().setFlushMode(FlushMode.MANUAL);

      try {
         EmployeeList employeeList = scheduleModel.getEmployeeList();
         for (EmployeeData employeeData : employeeList.getEmployeeDataList()) {
            ScheduleCalcDataSet dataSet = employeeData.getDataSet();
            schedulesTimeCardCalculator.calculateScheduleCalcDataSet(dataSet);
            employeeAlertAPI.refreshRuleAlerts(dataSet.getEmployeeID());
         }
      }
      finally {
         factory.getCurrentSession().flush();
         factory.getCurrentSession().setFlushMode(oldFlushMode);
      }
   }

   private void deletePriorSchedules(ScheduleModel scheduleModel, boolean systemScheduleAuditEnabled) {
      ShiftList oldShiftList = scheduleModel.getOldShiftList();

      employeeShiftDAO.bulkDeleteByShiftID(oldShiftList.getEmployeeShiftIDs());
   }

   private void clearOldShiftList(ScheduleModel scheduleModel) {
      scheduleModel.getOldShiftList().getEmployeeShifts().clear();
   }

   private void auditChanges(ScheduleModel scheduleModel, boolean systemScheduleAuditEnabled, boolean systemPlannedShiftAuditEnabled) {
      if (systemScheduleAuditEnabled) {
         auditScheduleChanges(scheduleModel);
      }
      if (systemPlannedShiftAuditEnabled) {
         auditPlannedShiftChanges(scheduleModel);
      }
   }

   private void auditScheduleChanges(ScheduleModel scheduleModel) {

      List<SchedulingShiftAudit> auditsToSave = new ArrayList<>();
      ShiftList oldShiftList = scheduleModel.getOldShiftList();
      ShiftList newShiftList = scheduleModel.getNewShiftList();
      Set<Integer> duplicatedNewShiftIds = new HashSet<>();

      oldShiftList.getEmployeeShifts().forEach(oldShift -> {
         Optional<EmployeeShift> matchingShift = newShiftList.getEmployeeShifts().stream().filter(newShift -> newShift.getStartDateTime().equals(oldShift.getStartDateTime()) &&
                                                                      newShift.getEndDateTime().equals(oldShift.getEndDateTime()) &&
                                                                      newShift.getEmployeeID() == oldShift.getEmployeeID() &&
                                                                      newShift.getJob().getID() == oldShift.getJob().getID() &&
                                                                      newShift.getShiftDate().equals(oldShift.getShiftDate())
         ).findFirst();
         if (!matchingShift.isPresent()) {
            SchedulingShiftAudit deleteAudit = createDeletedScheduleAudit(oldShift);
            if (deleteAudit != null) {
               auditsToSave.add(deleteAudit);
            }
         } else {
            duplicatedNewShiftIds.add(matchingShift.get().getID());
         }
      });
      newShiftList.getEmployeeShifts().forEach(newShift -> {
         if (!duplicatedNewShiftIds.contains(newShift.getID())) {
            auditsToSave.add(createAddedShiftAudit(newShift));
         }
      });
      if (!auditsToSave.isEmpty()) {
         schedulingShiftAuditDAO.saveAll(auditsToSave);
      }
   }

   private SchedulingShiftAudit createDeletedScheduleAudit(EmployeeShift shift) {
      return schedulingShiftAuditDAO.createSchedulingShiftAuditForSystemTaskWithNullPlannedShift(shift, ResourceMgr.lookup("res_shiftDeletedByGenerateSchedules"));
   }

   private SchedulingShiftAudit createAddedShiftAudit(EmployeeShift shift) {
      return schedulingShiftAuditDAO.createSchedulingShiftAuditForSystemTask(shift.getPlannedShift(), shift, ResourceMgr.lookup("res_shiftCreatedByGenerateSchedules"));
   }

   private void auditPlannedShiftChanges(ScheduleModel scheduleModel) {

      plannedShiftAuditDAO.saveAddAudit(scheduleModel.getProperty(), scheduleModel.getNewShiftList().getPlannedShifts());

      List<PlannedShiftAudit> unscheduledPlannedShiftAudits = getUnscheduledPlannedShiftAudits(scheduleModel);
      plannedShiftAuditDAO.saveAll(unscheduledPlannedShiftAudits);

      List<PlannedShiftAudit> scheduledPlannedShiftAudits = getScheduledPlannedShiftAudits(scheduleModel);
      plannedShiftAuditDAO.saveAll(scheduledPlannedShiftAudits);
   }

   private List<PlannedShiftAudit> getUnscheduledPlannedShiftAudits(ScheduleModel scheduleModel) {

      Set<Integer> scheduledPlannedShiftIds = scheduleModel.getNewShiftList()
                                                           .getEmployeeShifts()
                                                           .stream()
                                                           .map(it -> it.getPlannedShift().getID())
                                                           .collect(Collectors.toSet());
      return scheduleModel.getClearedEmployeeShiftsMap()
                          .entrySet()
                          .stream()
                          .filter(it -> !scheduledPlannedShiftIds.contains(it.getKey().getID()))
                          .map(it -> plannedShiftAuditDAO.createModifyAudit(scheduleModel.getProperty(),
                                                                            it.getKey(),
                                                                            it.getValue(),
                                                                            it.getKey(),
                                                                            null))
                          .collect(Collectors.toList());
   }

   private List<PlannedShiftAudit> getScheduledPlannedShiftAudits(ScheduleModel scheduleModel) {

      Map<Integer, EmployeeShift> unscheduledPlannedShiftMap = scheduleModel.getClearedEmployeeShiftsMap()
                                                                            .entrySet()
                                                                            .stream()
                                                                            .collect(Collectors.toMap(it -> it.getKey().getID(),
                                                                                                      Map.Entry::getValue));
      return scheduleModel.getNewShiftList()
                          .getEmployeeShifts()
                          .stream()
                          .map(it -> {
                             PlannedShift plannedShift = it.getPlannedShift();
                             EmployeeShift oldEmployeeShift = unscheduledPlannedShiftMap.get(plannedShift.getID());
                             return plannedShiftAuditDAO.createModifyAudit(scheduleModel.getProperty(),
                                                                           plannedShift,
                                                                           oldEmployeeShift,
                                                                           plannedShift,
                                                                           it);
                          })
                          .collect(Collectors.toList());
   }

   private void saveNewSchedules(ScheduleModel scheduleModel) {
      ShiftList newShiftList = scheduleModel.getNewShiftList();

      for (PlannedShift plannedShift : newShiftList.getPlannedShifts()) {
         plannedShiftDAO.save(plannedShift);
      }

      for (EmployeeShift employeeShift : newShiftList.getEmployeeShifts()) {
         employeeShiftDAO.save(employeeShift);
      }
   }
}
