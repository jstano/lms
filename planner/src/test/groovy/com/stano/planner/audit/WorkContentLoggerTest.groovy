package com.stano.planner.audit

import com.stano.planner.engine.audit.WorkContentLogger
import com.stano.planner.engine.entities.DistributionMethod
import com.stano.planner.engine.entities.NonFlowedDistributionMethod
import com.stano.planner.engine.entities.Units
import com.stano.planner.engine.entities.WorkType
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.RecurringTaskStandard
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.SpreadStandard
import com.stano.planner.engine.entities.WorkContentLog
import com.stano.planner.engine.entities.WorkContentLogDetail
import java.time.LocalTime
import spock.lang.Specification

public class WorkContentLoggerTest extends Specification {


   def testGetCurrentWorkContentLogNotEmpty() {

      def workContentLog = new WorkContentLog()
      def workContentLogger = new WorkContentLogger()
      workContentLogger.addWorkContentLog(workContentLog)

      expect:
      workContentLogger.getCurrentWorkContentLog() == workContentLog

   }

   def testGetCurrentWorkContentLogIsEmpty() {

      when:
      new WorkContentLogger().getCurrentWorkContentLog()

      then:
      thrown(IllegalStateException)
   }

   def "initialize with an empty WorkContentLogger"() {

      def workContentLogger = new WorkContentLogger()
      def workContentLog = new WorkContentLog()
      workContentLogger.addWorkContentLog(workContentLog)
   }

   def "add workContentLogDetail"() {
      def workContentLogger = new WorkContentLogger()
      def workContentLog = new WorkContentLog()
      workContentLogger.addWorkContentLog(workContentLog)
      workContentLogger.addWorkContentLogDetail(buildWorkContentLogDetail())
   }

   WorkContentLogDetail buildWorkContentLogDetail() {
      def workContentLogDetail = new WorkContentLogDetail()
      workContentLogDetail.setKbi(Mock(KBI))
      workContentLogDetail.workType = WorkType.VARIABLE
      workContentLogDetail.units = Units.HOURS
      workContentLogDetail.formula = "2 + 2"
      workContentLogDetail.distributionMethod = DistributionMethod.FLOWED

      return workContentLogDetail
   }

   def createNewWorkContentLogDetailfromShiftRelatedStandardTest() {

      def workContentLog = new WorkContentLog()
      def kbi = Mock(KBI)
      def workType = WorkType.DAILY
      def units = Units.HOURS
      def distributionMethod = DistributionMethod.FLOWED
      def earliestWorkStartTime = LocalTime.of(8, 0)
      def latestWorkEndTime = LocalTime.of(16, 0)
      def ignoreRetention = true
      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi, workType: workType, units: units, distributionMethod: distributionMethod,
                                                          earliestWorkStartTime: earliestWorkStartTime, latestWorkEndTime: latestWorkEndTime,
                                                          ignoreRetention: ignoreRetention)

      def workContentLogger = new WorkContentLogger()
      workContentLogger.addWorkContentLog(workContentLog)

      when:
      def results = workContentLogger.createNewWorkContentLogDetail(shiftRelatedStandard)

      then:
      results.workContentLog == workContentLog
      results.kbi == kbi
      results.workType == workType
      results.units == units
      results.distributionMethod == distributionMethod
      results.earliestWorkStartTime == earliestWorkStartTime
      results.latestWorkEndTime == latestWorkEndTime
      results.ignoreRetention == ignoreRetention
      results.formula == null
   }

   def createNewWorkContentLogDetailFromSpreadStandardTest() {

      def workContentLog = new WorkContentLog()
      def kbi = Mock(KBI)
      def spreadStandard = new SpreadStandard(kbi: kbi)

      def workContentLogger = new WorkContentLogger()
      workContentLogger.addWorkContentLog(workContentLog)

      when:
      def results = workContentLogger.createNewWorkContentLogDetail(spreadStandard)

      then:
      results.workContentLog == workContentLog
      results.kbi == kbi
      results.workType == WorkType.DAILY
      results.units == Units.HOURS
      results.distributionMethod == DistributionMethod.NON_FLOWED
      results.earliestWorkStartTime == null
      results.latestWorkEndTime == null
      results.ignoreRetention == null
      results.formula == "spread"
   }

   def createNewWorkContentLogDetailFromRecurringTaskStandardTest() {

      def workContentLog = new WorkContentLog()
      def kbi = Mock(KBI)
      def recurringStandard = new RecurringTaskStandard(kbi: kbi)

      def workContentLogger = new WorkContentLogger()
      workContentLogger.addWorkContentLog(workContentLog)

      when:
      def results = workContentLogger.createNewWorkContentLogDetail(recurringStandard)

      then:
      results.workContentLog == workContentLog
      results.kbi == kbi
      results.workType == WorkType.RECURRING_TASK
      results.units == Units.HOURS
      results.distributionMethod == DistributionMethod.NON_FLOWED
      results.nonFlowedDistributionMethod == NonFlowedDistributionMethod.BEGINNING
      results.earliestWorkStartTime == null
      results.latestWorkEndTime == null
      results.ignoreRetention == null

   }

   def testCreateNewNonFlowedWorkContentLogDetail() {

      def workContentLog = new WorkContentLog()

      def workContentLogger = new WorkContentLogger()
      workContentLogger.addWorkContentLog(workContentLog)

      when:
      def results = workContentLogger.createNewNonFlowedWorkContentLogDetail()

      then:
      results.getDistributionMethod() == DistributionMethod.NON_FLOWED


   }
}
