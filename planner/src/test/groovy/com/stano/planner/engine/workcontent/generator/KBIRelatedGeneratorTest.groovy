package com.stano.planner.engine.workcontent.generator

import com.stano.planner.engine.audit.WorkContentLogger
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.saver.PlannerSaver
import com.stano.planner.engine.main.saver.PlannerSaverFactory
import com.stano.planner.engine.workcontent.kbirelated.KBIRelatedGenerator
import com.stano.planner.engine.workcontent.kbirelated.KbiRelatedResults
import com.stano.planner.engine.workcontent.kbirelated.KbiRelatedStandardsProcessor
import spock.lang.Specification

public class KBIRelatedGeneratorTest extends Specification {

   def "test generate work content logging disabled"() {

      def job = Mock(Assignment)
      def plannerSettings = Mock(PlannerSettings)
      def plannerModel = Mock(PlannerModel)
      def plannerSaver = Mock(PlannerSaver)
      def workContentLogger = Mock(WorkContentLogger)

      def plannedShifts = []
      def workContents = []

      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getPlannedShifts() >> plannedShifts
      flowedResults.getWorkContents() >> workContents
      flowedResults.getWorkContentLogger() >> workContentLogger

      workContentLogger.getWorkContentLogList() >> []

      plannerModel.isWorkContentLoggingEnabled() >> false
      plannerModel.getKbiRelatedResults() >> flowedResults

      def plannerSaverFactory = Mock(PlannerSaverFactory)
      plannerSaverFactory.getPlannerSaver(plannerModel) >> plannerSaver

      def flowedStandardsProcessor = Mock(KbiRelatedStandardsProcessor)

      def flowedGenerator = new KBIRelatedGenerator()
      flowedGenerator.kbiRelatedStandardsProcessor = flowedStandardsProcessor
      flowedGenerator.plannerSaverFactory = plannerSaverFactory

      when:
      flowedGenerator.generate(job, plannerModel, plannerSettings)

      then:
      1 * flowedStandardsProcessor.processShiftDates(job, plannerModel, plannerSettings)

      then:
      1 * plannerSaver.saveWorkContent(plannerModel, workContents);

      then:
      1 * plannerSaver.savePlannedShifts(plannerModel, plannedShifts);

      then:
      1 * flowedResults.clear()

      then:
      0 * plannerSaver.saveWorkContentLogs(plannerModel)
   }

   def "test generate work content logging enabled"() {

      def job = Mock(Assignment)
      def plannerSettings = Mock(PlannerSettings)
      def plannerModel = Mock(PlannerModel)
      def plannerSaver = Mock(PlannerSaver)
      def workContentLogger = Mock(WorkContentLogger)

      def plannedShifts = []
      def workContents = []

      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getPlannedShifts() >> plannedShifts
      flowedResults.getWorkContents() >> workContents
      flowedResults.getWorkContentLogger() >> workContentLogger

      workContentLogger.getWorkContentLogList() >> []

      plannerModel.isLogCalculations() >> true
      plannerModel.getKbiRelatedResults() >> flowedResults

      def plannerSaverFactory = Mock(PlannerSaverFactory)
      plannerSaverFactory.getPlannerSaver(plannerModel) >> plannerSaver

      def flowedStandardsProcessor = Mock(KbiRelatedStandardsProcessor)

      def flowedGenerator = new KBIRelatedGenerator()
      flowedGenerator.kbiRelatedStandardsProcessor = flowedStandardsProcessor
      flowedGenerator.plannerSaverFactory = plannerSaverFactory

      when:
      flowedGenerator.generate(job, plannerModel, plannerSettings)

      then:
      1 * flowedStandardsProcessor.processShiftDates(job, plannerModel, plannerSettings)

      then:
      1 * plannerSaver.saveWorkContent(plannerModel, workContents);

      then:
      1 * plannerSaver.savePlannedShifts(plannerModel, plannedShifts);

      then:
      1 * plannerSaver.saveWorkContentLogs(plannerModel)

      then:
      1 * flowedResults.clear()
   }
}
