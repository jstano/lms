package com.stano.planner.engine.main.loader.environmentdata

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import com.stano.planner.engine.main.model.ForecastStructure
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.repositories.EnvStatDAO
import com.stano.planner.engine.entities.EnvStat
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.KBI
import java.time.LocalDate
import spock.lang.Specification

public class AbstractEnvironmentDataLoaderTest extends Specification {

   void testLoadEnvironmentData() {

      def kbi = new KBI(ID: 100)
      def date = LocalDate.of(2013, 1, 1)
      def dateRange = ArbitraryDateRange.of(date)

      def kbis = [kbi]
      def revenueCenters = []

      def environment200 = new Environment(ID: 200)
      def environment201 = new Environment(ID: 201)
      def envStat300 = new EnvStat(ID: 300, KBI: kbi, date: date, forecastEnvironment: environment200)
      def envStat301 = new EnvStat(ID: 301, KBI: kbi, date: date, actualEnvironment: environment201)

      def environmentData = new EnvironmentData()
      def forecastStructure = new ForecastStructure(kbis, revenueCenters)

      def plannerModel = new PlannerModel()
      plannerModel.environmentData = environmentData
      plannerModel.forecastStructure = forecastStructure
      plannerModel.dates = dateRange

      def envStatDAO = Mock(EnvStatDAO)
      envStatDAO.getEnvStatsByKBI(kbis, dateRange) >> [envStat300, envStat301]

      def forecastEnvironmentDataLoader = new ForecastEnvironmentDataLoader()
      forecastEnvironmentDataLoader.envStatDAO = envStatDAO

      when:
      forecastEnvironmentDataLoader.loadEnvironmentData(plannerModel)

      then:
      plannerModel.environmentData.getEnvironmentForKBIAndDate(kbi, date)
   }
}
