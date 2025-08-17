package com.stano.planner.engine.main.loader.environmentdata


import com.stano.planner.engine.entities.EnvStat
import com.stano.planner.engine.entities.Environment
import spock.lang.Specification

public class ForecastEnvironmentDataLoaderTest extends Specification {

   void testGetEnvironment() {

      def environment1 = new Environment(ID: 101)
      def environment2 = new Environment(ID: 102)
      def envStat = new EnvStat(actualEnvironment: environment1, forecastEnvironment: environment2)

      def forecastEnvironmentDataLoader = new ForecastEnvironmentDataLoader()

      expect:
      forecastEnvironmentDataLoader.getEnvironment(envStat) == environment2
   }

   void testGetEnvironmentReturnNull() {

      def envStat = new EnvStat()

      def forecastEnvironmentDataLoader = new ForecastEnvironmentDataLoader()

      expect:
      forecastEnvironmentDataLoader.getEnvironment(envStat) == null
   }
}
