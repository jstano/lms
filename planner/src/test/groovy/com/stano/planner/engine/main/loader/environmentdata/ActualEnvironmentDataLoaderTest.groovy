package com.stano.planner.engine.main.loader.environmentdata


import com.stano.planner.engine.entities.EnvStat
import com.stano.planner.engine.entities.Environment
import spock.lang.Specification

public class ActualEnvironmentDataLoaderTest extends Specification {

   void testGetEnvironment() {

      def environment1 = new Environment(ID: 101)
      def environment2 = new Environment(ID: 102)
      def envStat = new EnvStat(actualEnvironment: environment1, forecastEnvironment: environment2)

      def actualEnvironmentDataLoader = new ActualEnvironmentDataLoader()

      expect:
      actualEnvironmentDataLoader.getEnvironment(envStat) == environment1
   }

   void testGetEnvironmentReturnNull() {

      def envStat = new EnvStat()

      def actualEnvironmentDataLoader = new ActualEnvironmentDataLoader()

      expect:
      actualEnvironmentDataLoader.getEnvironment(envStat) == null
   }
}
