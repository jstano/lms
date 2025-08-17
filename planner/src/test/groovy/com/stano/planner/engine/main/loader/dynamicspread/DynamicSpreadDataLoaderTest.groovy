package com.stano.planner.engine.main.loader.dynamicspread

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ForecastStructure
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.ValueType
import com.stano.planner.engine.repositories.DynamicSpreadValueDAO
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.DynamicSpreadValue
import spock.lang.Specification

import static com.stano.planner.testutils.DateTimeTestUtils.ld

class DynamicSpreadDataLoaderTest extends Specification {

   final static kbi1 = new KBI(id: 1)
   final static kbi2 = new KBI(id: 2)
   final static kbi3 = new KBI(id: 3)
   final static date1 = ld(2016, 1, 25)
   final static date2 = ld(2016, 1, 26)

   def "ensure the data is loaded correctly"() {

      def dynamicSpreadValueDAO = Mock(DynamicSpreadValueDAO)
      def testDateRange = new ArbitraryDateRange(ld(2016, 1, 24), ld (2016, 1, 31))

      given: "the mocked DAO returns a list of dynamic spread values for different KBIs and Dates"
      dynamicSpreadValueDAO.findByKBIIdsAndDateRangeAndType([1, 2, 3], testDateRange, ValueType.FORECAST) >> buildList()

      and: " planner model with the KBIs loaded into it."
      def plannerModel = new PlannerModel(forecastStructure: new ForecastStructure([kbi1, kbi2, kbi3], []), dates: testDateRange, plannerMode: PlannerMode.PROJECTED)

      and: "a new forecast Dynamic spread loader"
      def loader = new DynamicSpreadDataLoader()
      loader.dynamicSpreadValueDAO = dynamicSpreadValueDAO

      when: "the data is to be loaded, and returned as a provider"
      def provider = loader.load(plannerModel)

      then: "the correctly loaded data is returned"
      provider.dynamicSpreadValuesByKbiIdAndDate.size() == 2
      with(provider.dynamicSpreadValuesByKbiIdAndDate.get(kbi1.id)) {dates ->
         assert dates.size() == 2
         with(dates.get(date1)) {values ->
            assert values.size() == 288
            values[0..12].each {it ->
               assert it == 0
            }
            assert values[13] == 131
            assert values[14] == 139
            assert values[15] == 141
            assert values[16] == 142

            values[17..287].each {it ->
               assert it == 0
            }
         }
         with(dates.get(date2)) { values ->
            assert values.size() == 288
            values[0..12].each { it ->
               assert it == 0
            }
            assert values[13] == 231
            values[14..24].each { it ->
               assert it == 0
            }
            assert values[25] == 240
            assert values[26] == 241

            values[27..287].each { it ->
               assert it == 0
            }
         }
      }
      with(provider.dynamicSpreadValuesByKbiIdAndDate.get(kbi2.id)) {dates ->
         assert dates.size() == 1
         with(dates.get(date1)) {values ->
            assert values.size() == 288
            values[0..18].each {it ->
               assert it == 0
            }
            assert values[19] == 190
            assert values[20] == 200

            values[21..287].each {it ->
               assert it == 0
            }
         }
      }
   }

   def buildList() {
      return [
         new DynamicSpreadValue(kbi: kbi1, statDate: date1, type: ValueType.FORECAST, periodNo: 13, value: 131),
         new DynamicSpreadValue(kbi: kbi1, statDate: date2, type: ValueType.FORECAST, periodNo: 13, value: 231),
         new DynamicSpreadValue(kbi: kbi1, statDate: date1, type: ValueType.FORECAST, periodNo: 14, value: 139),
         new DynamicSpreadValue(kbi: kbi1, statDate: date1, type: ValueType.FORECAST, periodNo: 15, value: 141),
         new DynamicSpreadValue(kbi: kbi2, statDate: date1, type: ValueType.FORECAST, periodNo: 19, value: 190),
         new DynamicSpreadValue(kbi: kbi1, statDate: date1, type: ValueType.FORECAST, periodNo: 16, value: 142),
         new DynamicSpreadValue(kbi: kbi1, statDate: date2, type: ValueType.FORECAST, periodNo: 25, value: 240),
         new DynamicSpreadValue(kbi: kbi1, statDate: date2, type: ValueType.FORECAST, periodNo: 26, value: 241),
         new DynamicSpreadValue(kbi: kbi2, statDate: date1, type: ValueType.FORECAST, periodNo: 20, value: 200)
      ]
   }
}
