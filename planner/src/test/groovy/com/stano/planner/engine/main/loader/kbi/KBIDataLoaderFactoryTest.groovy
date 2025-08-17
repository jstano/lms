package com.stano.planner.engine.main.loader.kbi

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.entities.PlannerMode
import org.springframework.context.ApplicationContext
import spock.lang.Specification

public class KBIDataLoaderFactoryTest extends Specification {

   void testGetKBIDataLoader() {

      def forecastKBIDataLoader = Mock(ForecastKBIDataLoader)
      def actualKBIDataLoader = Mock(ActualKBIDataLoader)
      def budgetKBIDataLoader = Mock(BudgetKBIDataLoader)

      def applicationContext = Mock(ApplicationContext)
      applicationContext.getBean(ForecastKBIDataLoader) >> forecastKBIDataLoader
      applicationContext.getBean(ActualKBIDataLoader) >> actualKBIDataLoader
      applicationContext.getBean(BudgetKBIDataLoader) >> budgetKBIDataLoader

      def projectedPlannerModel = Mock(PlannerModel)
      projectedPlannerModel.getPlannerMode() >> PlannerMode.PROJECTED

      def standardPlannerModel = Mock(PlannerModel)
      standardPlannerModel.getPlannerMode() >> PlannerMode.STANDARD

      def budgetPlannerModel = Mock(PlannerModel)
      budgetPlannerModel.getPlannerMode() >> PlannerMode.BUDGET

      def kbiDataLoaderFactory = new KBIDataLoaderFactory()
      kbiDataLoaderFactory.applicationContext = applicationContext

      expect:
      kbiDataLoaderFactory.getKBIDataLoader(projectedPlannerModel) == forecastKBIDataLoader
      kbiDataLoaderFactory.getKBIDataLoader(standardPlannerModel) == actualKBIDataLoader
      kbiDataLoaderFactory.getKBIDataLoader(budgetPlannerModel) == budgetKBIDataLoader
   }
}
