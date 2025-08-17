package com.stano.planner.engine.main.loader.kbi

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ForecastStructure
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.repositories.KBIStatDAO
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.KBIStat
import java.time.LocalDate
import spock.lang.Specification

public class ForecastKBIDataLoaderTest extends Specification {

   void testPopulateKBIData() {

      def date = LocalDate.of(2013, 1, 1)
      def dateRange = ArbitraryDateRange.of(date)

      def kbiMap = new HashMap<KBI, Map<LocalDate, Integer>>()
      def kbi = Mock(KBI)
      def kbiList = [kbi]

      def forecastStructure = Mock(ForecastStructure)
      forecastStructure.getKbis() >> kbiList

      def plannerModel = Mock(PlannerModel)
      plannerModel.getDatesForKBILoader() >> dateRange
      plannerModel.getKbiMap() >> kbiMap
      plannerModel.getForecastStructure() >> forecastStructure

      def kbiStat = new KBIStat(KBI: kbi, date: date, adjValue: 100, actValue: 200)

      def kbiStatDAO = Mock(KBIStatDAO)
      kbiStatDAO.getKBIStatsByKBI(kbiList, plannerModel.getDatesForKBILoader()) >> [kbiStat]

      def forecastKBIDataLoader = new ForecastKBIDataLoader()
      forecastKBIDataLoader.kbiStatDAO = kbiStatDAO

      when:
      forecastKBIDataLoader.loadKBIData(plannerModel)

      then:
      kbiMap.size() == 1
      kbiMap.get(kbi).get(date) == 100
   }
}
