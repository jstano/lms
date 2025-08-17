package com.stano.planner.engine.workcontent.generator

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.saver.PlannerSaver
import com.stano.planner.engine.main.saver.PlannerSaverFactory
import com.stano.planner.engine.workcontent.salaried.SalariedGenerator
import com.stano.planner.engine.workcontent.salaried.SalariedStandardProcessor
import spock.lang.Specification

public class SalariedGeneratorTest extends Specification {

   void testGenerate() {

      def job = Mock(Assignment)
      def plannerModel = Mock(PlannerModel)
      def plannerSettings = Mock(PlannerSettings)
      def jobLaborDataList = []

      def plannerSaver = Mock(PlannerSaver)

      def salariedStandardProcessor = Mock(SalariedStandardProcessor)
      def plannerSaverFactory = Mock(PlannerSaverFactory)

      plannerSaverFactory.getPlannerSaver(plannerModel) >> plannerSaver

      def salariedGenerator = new SalariedGenerator()
      salariedGenerator.salariedStandardProcessor = salariedStandardProcessor
      salariedGenerator.plannerSaverFactory = plannerSaverFactory

      when:
      salariedGenerator.generate(job, plannerModel, plannerSettings)

      then:
      1 * salariedStandardProcessor.processStandards(job, plannerModel, plannerSettings) >> jobLaborDataList

      then:
      1 * plannerSaver.saveSalariedHours(plannerModel,jobLaborDataList)
   }
}
