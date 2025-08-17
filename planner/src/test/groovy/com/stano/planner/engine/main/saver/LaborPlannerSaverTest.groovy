package com.stano.planner.engine.main.saver

import com.stano.planner.engine.audit.WorkContentLogger
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.workcontent.kbirelated.KbiRelatedResults
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.repositories.PlannedShiftAuditDAO
import com.stano.planner.engine.repositories.PlannedShiftDAO
import com.stano.planner.engine.repositories.WorkContentDAO
import com.stano.planner.engine.repositories.WorkContentLogDAO
import com.stano.planner.engine.entities.JobLaborData
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.WorkContent
import com.stano.planner.engine.entities.WorkContentLog
import spock.lang.Specification

public class LaborPlannerSaverTest extends Specification {

   void testSaveSalariedHours() {

      def plannerModel = Mock(PlannerModel)
      def jobLaborDataList = [Mock(JobLaborData), Mock(JobLaborData)]

      def salariedLaborSaver = Mock(SalariedLaborSaver)

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.salariedLaborSaver = salariedLaborSaver

      when:
      laborPlannerSaver.saveSalariedHours(plannerModel, jobLaborDataList)

      then:
      1 * salariedLaborSaver.saveSalariedHours(plannerModel, jobLaborDataList)
   }

   void testSaveWorkContentProjectedPlannerMode() {

      def workContentDAO = Mock(WorkContentDAO)
      def plannerModel = Mock(PlannerModel)
      def laborStructure = Mock(LaborStructure)

      def workContent1 = Mock(WorkContent)
      def workContent2 = Mock(WorkContent)

      plannerModel.getLaborStructure() >> laborStructure

      def workContentList = [workContent1, workContent2]

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.workContentDAO = workContentDAO

      when:
      laborPlannerSaver.saveWorkContent(plannerModel, workContentList)

      then:
      1 * workContentDAO.insertAll(workContentList)
   }

   void testSaveWorkContentStandardPlannerMode() {

      def workContentDAO = Mock(WorkContentDAO)
      def plannerModel = Mock(PlannerModel)
      def laborStructure = Mock(LaborStructure)
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD
      plannerModel.getLaborStructure() >> laborStructure

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.workContentDAO = workContentDAO

      def workContentList = [Mock(WorkContent), Mock(WorkContent)]

      when:
      laborPlannerSaver.saveWorkContent(plannerModel, workContentList)

      then:
      1 * workContentDAO.insertAll(workContentList)
   }

   void testSavePlannedShiftsProjectedPlannerMode() {

      def plannedShiftDAO = Mock(PlannedShiftDAO)
      def plannedShiftAuditDAO = Mock(PlannedShiftAuditDAO)
      def plannerModel = new PlannerModel(property: new Property(), auditSystemPlannedShifts: audit)

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.plannedShiftDAO = plannedShiftDAO
      laborPlannerSaver.plannedShiftAuditDAO = plannedShiftAuditDAO

      def plannedShift1 = new PlannedShift(shiftType: PlanType.FORECAST)
      def plannedShift2 = new PlannedShift(shiftType: PlanType.GENERATED)

      def plannedShiftList = [plannedShift1, plannedShift2]

      when:
      laborPlannerSaver.savePlannedShifts(plannerModel, plannedShiftList)

      then:
      1 * plannedShiftDAO.saveAll(plannedShiftList)

      then:
      auditCalls * plannedShiftAuditDAO.saveAddAudit(plannerModel.property, [plannedShift1])

      where:
      audit | auditCalls
      true  | 1
      false | 0
   }

   void testSavePlannedShiftsStandardPlannerMode() {

      def plannedShiftDAO = Mock(PlannedShiftDAO)
      def plannedShiftAuditDAO = Mock(PlannedShiftAuditDAO)
      def plannerModel = new PlannerModel(property: new Property(), auditSystemPlannedShifts: audit, plannerMode: PlannerMode.STANDARD)

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.plannedShiftDAO = plannedShiftDAO
      laborPlannerSaver.plannedShiftAuditDAO = plannedShiftAuditDAO

      def plannedShift1 = new PlannedShift(shiftType: PlanType.FORECAST)
      def plannedShift2 = new PlannedShift(shiftType: PlanType.STANDARD)

      def plannedShiftList = [plannedShift1, plannedShift2]

      when:
      laborPlannerSaver.savePlannedShifts(plannerModel, plannedShiftList)

      then:
      1 * plannedShiftDAO.saveAll(plannedShiftList)

      then:
      auditCalls * plannedShiftAuditDAO.saveAddAudit(plannerModel.property, [plannedShift1])

      where:
      audit | auditCalls
      true  | 1
      false | 0
   }

   void testSaveWorkContentLogsLoggingEnabled() {

      def workContentLogDAO = Mock(WorkContentLogDAO)

      def workContentLogList = [Mock(WorkContentLog), Mock(WorkContentLog)]

      def workContentLogger = Mock(WorkContentLogger)
      workContentLogger.getWorkContentLogList() >> workContentLogList

      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      def plannerModel = Mock(PlannerModel)
      plannerModel.isLogCalculations() >> true
      plannerModel.getKbiRelatedResults() >> flowedResults

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.workContentLogDAO = workContentLogDAO

      when:
      laborPlannerSaver.saveWorkContentLogs(plannerModel)

      then:
      1 * workContentLogDAO.insertAllAndEvict(workContentLogList)
   }

   void testSaveWorkContentLogsLoggingDisabled() {

      def workContentLogDAO = Mock(WorkContentLogDAO)

      def workContentLogList = [Mock(WorkContentLog), Mock(WorkContentLog)]

      def workContentLogger = Mock(WorkContentLogger)
      workContentLogger.getWorkContentLogList() >> workContentLogList

      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      def plannerModel = Mock(PlannerModel)
      plannerModel.isLogCalculations() >> false

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.workContentLogDAO = workContentLogDAO

      when:
      laborPlannerSaver.saveWorkContentLogs(plannerModel)

      then:
      0 * workContentLogDAO.insertAllAndEvict(workContentLogList)
   }

   def "test evictAllWorkContents"() {
      def workContentDAO = Mock(WorkContentDAO)
      def workContents = [new WorkContent(), new WorkContent()]

      def laborPlannerSaver = new LaborPlannerSaver()
      laborPlannerSaver.workContentDAO = workContentDAO

      when: "evict all is called with a list"
      laborPlannerSaver.evictAllWorkContents(workContents)

      then:
      1 * workContentDAO.evictAllWithPreFlush(workContents)
   }
}
