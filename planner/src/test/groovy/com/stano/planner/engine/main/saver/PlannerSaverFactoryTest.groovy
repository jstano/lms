package com.stano.planner.engine.main.saver

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.entities.PlannerMode
import spock.lang.Specification

public class PlannerSaverFactoryTest extends Specification {

   void testGetPlannerSaver() {

      def projectedPlannerModel = Mock(PlannerModel)
      def standardPlannerModel = Mock(PlannerModel)
      def projectForcastPlannerModel = Mock(PlannerModel)
      def reProjectPlannerModel = Mock(PlannerModel)

      projectedPlannerModel.getPlannerMode() >> PlannerMode.PROJECTED
      standardPlannerModel.getPlannerMode() >> PlannerMode.STANDARD
      projectForcastPlannerModel.getPlannerMode() >> PlannerMode.PROJECTED_FORECAST_ONLY
      reProjectPlannerModel.getPlannerMode() >> PlannerMode.RE_PROJECT

      def laborPlannerSaver = Mock(LaborPlannerSaver)

      def plannerSaverFactory = new PlannerSaverFactory()
      plannerSaverFactory.laborPlannerSaver = laborPlannerSaver

      expect:
      PlannerMode.values().size() == 5

      plannerSaverFactory.getPlannerSaver(projectedPlannerModel) instanceof LaborPlannerSaver
      plannerSaverFactory.getPlannerSaver(standardPlannerModel) instanceof LaborPlannerSaver
      plannerSaverFactory.getPlannerSaver(projectForcastPlannerModel) instanceof LaborPlannerSaver
      plannerSaverFactory.getPlannerSaver(reProjectPlannerModel) instanceof LaborPlannerSaver
   }
}
