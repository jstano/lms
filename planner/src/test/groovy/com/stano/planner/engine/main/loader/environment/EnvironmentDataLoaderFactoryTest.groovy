package com.stano.planner.engine.main.loader.environment

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.loader.environmentdata.ActualEnvironmentDataLoader
import com.stano.planner.engine.main.loader.environmentdata.EnvironmentDataLoaderFactory
import com.stano.planner.engine.main.loader.environmentdata.ForecastEnvironmentDataLoader
import com.stano.planner.engine.entities.PlannerMode
import org.springframework.context.ApplicationContext
import spock.lang.Specification

public class EnvironmentDataLoaderFactoryTest extends Specification {

   void testGetEnvironmentDataLoader() {

      def forecastEnvironmentDataLoader = Mock(ForecastEnvironmentDataLoader)
      def actualEnvironmentDataLoader = Mock(ActualEnvironmentDataLoader)

      def applicationContext = Mock(ApplicationContext)

      applicationContext.getBean(ForecastEnvironmentDataLoader) >> forecastEnvironmentDataLoader
      applicationContext.getBean(ActualEnvironmentDataLoader) >> actualEnvironmentDataLoader

      def projectedPlannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED)
      def standardPlannerModel = new PlannerModel(plannerMode: PlannerMode.STANDARD)

      def environmentDataLoaderFactory = new EnvironmentDataLoaderFactory()
      environmentDataLoaderFactory.applicationContext = applicationContext

      expect:
      environmentDataLoaderFactory.getEnvironmentDataLoader(projectedPlannerModel) == forecastEnvironmentDataLoader
      environmentDataLoaderFactory.getEnvironmentDataLoader(standardPlannerModel) == actualEnvironmentDataLoader
   }
}
