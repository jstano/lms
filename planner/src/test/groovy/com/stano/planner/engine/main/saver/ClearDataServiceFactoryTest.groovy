package com.stano.planner.engine.main.saver

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.entities.PlannerMode
import org.springframework.context.ApplicationContext
import spock.lang.Specification

public class ClearDataServiceFactoryTest extends Specification {

   void testGetClearDataService() {

      def budgetPlannerModel = Mock(PlannerModel)
      def projectedPlannerModel = Mock(PlannerModel)
      def standardPlannerModel = Mock(PlannerModel)

      budgetPlannerModel.getPlannerMode() >> PlannerMode.BUDGET
      projectedPlannerModel.getPlannerMode() >> PlannerMode.PROJECTED
      standardPlannerModel.getPlannerMode() >> PlannerMode.STANDARD

      def laborClearDataService = Mock(LaborClearDataService)

      def applicationContext = Mock(ApplicationContext)
      applicationContext.getBean(LaborClearDataService) >> laborClearDataService

      def clearDataServiceFactory = new ClearDataServiceFactory()
      clearDataServiceFactory.applicationContext = applicationContext

      expect:
      clearDataServiceFactory.getClearDataService(budgetPlannerModel) == null
      clearDataServiceFactory.getClearDataService(projectedPlannerModel) instanceof LaborClearDataService
      clearDataServiceFactory.getClearDataService(standardPlannerModel) instanceof LaborClearDataService
   }
}
