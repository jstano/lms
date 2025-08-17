package com.stano.planner.engine.main.loader.environmentdata

import com.stano.planner.engine.main.model.EnvironmentData
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.KBI
import java.time.LocalDate
import spock.lang.Specification

public class EnvironmentDataTest extends Specification {

   void testGetEnvironmentForKBIAndDate() {

      def kbi = new KBI(ID: 100)
      def date = LocalDate.of(2013, 1, 1)
      def environment = new Environment(ID: 200)

      def environmentData = new EnvironmentData()
      environmentData.add(kbi, date, environment)

      expect:
      environmentData.getEnvironmentForKBIAndDate(kbi, date) == environment
   }

   void testGetEnvironmentForKBIAndDateNullReturn() {

      def kbi = new KBI(ID: 100)
      def date = LocalDate.of(2013, 1, 1)

      def environmentData = new EnvironmentData()

      expect:
      environmentData.getEnvironmentForKBIAndDate(kbi, date) == null
   }
}
