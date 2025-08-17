package com.stano.planner.engine.workcontent

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.entities.PlannerMode
import spock.lang.Specification

public class WorkContentPrePostJobHandlerFactoryTest extends Specification {

   void testGetWorkContentProcessor() {

      def budgetPlannerModel = new PlannerModel(plannerMode: PlannerMode.BUDGET)
      def projectedPlannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED)
      def standardPlannerModel = new PlannerModel(plannerMode: PlannerMode.STANDARD)

      def budgetWorkContentPrePostJobHandler = Mock(BudgetWorkContentPrePostJobHandler)
      def laborWorkContentPrePostJobHandler = Mock(LaborWorkContentPrePostJobHandler)

      def workContentProcessorFactory = new WorkContentPrePostJobHandlerFactory()
      workContentProcessorFactory.budgetWorkContentPrePostJobHandler = budgetWorkContentPrePostJobHandler
      workContentProcessorFactory.laborWorkContentPrePostJobHandler = laborWorkContentPrePostJobHandler

      expect:
      workContentProcessorFactory.getWorkContentPrePostJobHandler(budgetPlannerModel) == budgetWorkContentPrePostJobHandler
      workContentProcessorFactory.getWorkContentPrePostJobHandler(projectedPlannerModel) == laborWorkContentPrePostJobHandler
      workContentProcessorFactory.getWorkContentPrePostJobHandler(standardPlannerModel) == laborWorkContentPrePostJobHandler
   }
}
