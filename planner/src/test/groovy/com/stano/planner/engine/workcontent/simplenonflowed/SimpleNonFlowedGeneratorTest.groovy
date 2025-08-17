package com.stano.planner.engine.workcontent.simplenonflowed

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.WorkContent
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.saver.PlannerSaver
import com.stano.planner.engine.main.saver.PlannerSaverFactory
import spock.lang.Specification

public class SimpleNonFlowedGeneratorTest extends Specification {

   void testGenerateNoWorkContentGenerated() {

      def job = Mock(Assignment)
      def plannerModel = Mock(PlannerModel)
      def plannerSettings = Mock(PlannerSettings)
      def plannerSaver = Mock(PlannerSaver)

      def simpleNonFlowedStandardsProcessor = Mock(SimpleNonFlowedStandardsProcessor)
      def plannedShiftCreator = Mock(PlannedShiftCreator)

      def plannerSaverFactory = Mock(PlannerSaverFactory)
      plannerSaverFactory.getPlannerSaver(plannerModel) >> plannerSaver

      def simpleNonFlowedGenerator = new SimpleNonFlowedGenerator()
      simpleNonFlowedGenerator.simpleNonFlowedStandardsProcessor = simpleNonFlowedStandardsProcessor
      simpleNonFlowedGenerator.plannedShiftCreator = plannedShiftCreator
      simpleNonFlowedGenerator.plannerSaverFactory = plannerSaverFactory

      when:
      simpleNonFlowedGenerator.generate(job, plannerModel, plannerSettings)

      then:
      1 * simpleNonFlowedStandardsProcessor.processStandards(job, plannerModel, plannerSettings) >> []

      then:
      0 * plannedShiftCreator.createPlannedShiftsFromWorkContents(_ as List<WorkContent>)
      0 * plannerSaver.saveWorkContent(plannerModel,_ as List<WorkContent>);
      0 * plannerSaver.savePlannedShifts(plannerModel,_ as List<PlannedShift>);
   }

   void testGenerate() {

      def job = Mock(Assignment)
      def plannerModel = Mock(PlannerModel)
      def plannerSettings = Mock(PlannerSettings)
      def plannerSaver = Mock(PlannerSaver)

      def simpleNonFlowedStandardsProcessor = Mock(SimpleNonFlowedStandardsProcessor)
      def plannedShiftCreator = Mock(PlannedShiftCreator)

      def plannerSaverFactory = Mock(PlannerSaverFactory)
      plannerSaverFactory.getPlannerSaver(plannerModel) >> plannerSaver

      def simpleNonFlowedGenerator = new SimpleNonFlowedGenerator()
      simpleNonFlowedGenerator.simpleNonFlowedStandardsProcessor = simpleNonFlowedStandardsProcessor
      simpleNonFlowedGenerator.plannedShiftCreator = plannedShiftCreator
      simpleNonFlowedGenerator.plannerSaverFactory = plannerSaverFactory

      def workContents = [new WorkContent(), new WorkContent()]
      def plannedShifts = [new PlannedShift(), new PlannedShift()]

      when:
      simpleNonFlowedGenerator.generate(job, plannerModel, plannerSettings)

      then:
      1 * simpleNonFlowedStandardsProcessor.processStandards(job, plannerModel, plannerSettings) >> workContents

      then:
      1 * plannerSaver.saveWorkContent(plannerModel,workContents);

      then:
      1 * plannedShiftCreator.createPlannedShiftsFromWorkContents(workContents) >> plannedShifts

      then:
      1 * plannerSaver.savePlannedShifts(plannerModel,plannedShifts);
   }
}
