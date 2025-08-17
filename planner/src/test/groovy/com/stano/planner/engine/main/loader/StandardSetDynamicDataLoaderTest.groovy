package com.stano.planner.engine.main.loader

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.loader.queryapis.StandardSetDynamicRangeDTO
import com.stano.planner.engine.main.loader.queryapis.StandardSetDynamicRangesDTO
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.repositories.StandardSetDAO
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.StandardSet
import java.time.LocalDate
import spock.lang.Specification

class StandardSetDynamicDataLoaderTest extends Specification {

   def testDate = LocalDate.of()
   def property = new Property(id: 32)
   def testDateRange = ArbitraryDateRange.of(testDate, testDate.plusDays(5))
   def plannerModel = new PlannerModel(property: property, dates: testDateRange, dynamicStandardSetsMode: true)
   def adrKBIId = 501
   def standardSetDynamicRanges = new StandardSetDynamicRangesDTO([new StandardSetDynamicRangeDTO(adrKBIId, 0, 150, 601),
                                                                   new StandardSetDynamicRangeDTO(adrKBIId, 151, 400, 602),
                                                                   new StandardSetDynamicRangeDTO(adrKBIId, 401, Integer.MAX_VALUE, 603)])

   def laborStandardsQueryAPI = Mock(LaborStandardsQueryAPI) {
      getStandardSetDynamicRanges(*_) >> { args ->
         assert args.size() == 1
         assert args[0] == property.ID
         return standardSetDynamicRanges
      }
   }

   def ss601 = new StandardSet(id: 601)
   def ss602 = new StandardSet(id: 602)
   def ss603 = new StandardSet(id: 603)
   def standardSetDAO = Mock(StandardSetDAO) {
      findByIDs(*_) >> { args ->
         assert args.size() == 1
         assert args[0].size() == 3
         assert args[0].containsAll([601, 602, 603])
         return [ss601, ss602, ss603]
      }
   }

   def kbiForecastDataResult = [
      (testDate)            : 400,
      (testDate.plusDays(1)): 401,
      (testDate.plusDays(2)): null,
      (testDate.plusDays(4)): 151
   ]

   def forecastingQueryAPI = Mock(ForecastingQueryAPI) {
      getManagerValueForKBIAndDates(*_) >> { args ->
         assert args.size() == 3
         assert args[0] == property.ID
         assert args[1] == adrKBIId
         assert args[2].size() == 6
         assert args[2].containsAll(testDateRange.getDates())
         return kbiForecastDataResult
      }
   }

   def kbiActualDataResult = [
      (testDate)            : 410,
      (testDate.plusDays(1)): 415,
      (testDate.plusDays(2)): 150,
      (testDate.plusDays(4)): null,
      (testDate.plusDays(5)): 151
   ]
   def actualsQueryAPI = Mock(ActualsQueryAPI) {
      getActualValueForKBIAndDates(*_) >> { args ->
         assert args.size() == 3
         assert args[0] == property.ID
         assert args[1] == adrKBIId
         assert args[2].size() == 6
         assert args[2].containsAll(testDateRange.getDates())
         return kbiActualDataResult
      }
   }

   def loader = new StandardSetDynamicDataLoader(laborStandardsQueryAPI, standardSetDAO, forecastingQueryAPI, actualsQueryAPI)

   def 'test forecast data load for DynamicStandardSets'() {
      plannerModel.plannerMode = PlannerMode.PROJECTED

      when:
      loader.loadDynamicRanges(plannerModel)

      then:
      plannerModel.getEffectiveDynamicStandardSets().size() == 6
      plannerModel.getStandardSet() == ss603
      plannerModel.getDynamicStandardSets().size() == 3
      plannerModel.getDynamicStandardSets().containsAll([ss601, ss602, ss603])
      plannerModel.getEffectiveDynamicStandardSets().get(testDate) == ss602
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(1)) == ss603
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(2)) == ss601
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(3)) == ss601
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(4)) == ss602
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(5)) == ss601
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate) == 400
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(1)) == 401
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(2)) == 0
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(3)) == 0
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(4)) == 151
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(5)) == 0
   }

   def 'test actuals data load for DynamicStandardSets'() {
      plannerModel.plannerMode = PlannerMode.STANDARD

      when:
      loader.loadDynamicRanges(plannerModel)

      then:
      plannerModel.getEffectiveDynamicStandardSets().size() == 6
      plannerModel.getStandardSet() == ss603
      plannerModel.getDynamicStandardSets().size() == 3
      plannerModel.getDynamicStandardSets().containsAll([ss601, ss602, ss603])
      plannerModel.getEffectiveDynamicStandardSets().get(testDate) == ss603
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(1)) == ss603
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(2)) == ss601
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(3)) == ss601
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(4)) == ss601
      plannerModel.getEffectiveDynamicStandardSets().get(testDate.plusDays(5)) == ss602
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate) == 410
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(1)) == 415
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(2)) == 150
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(3)) == 0
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(4)) == 0
      plannerModel.getDynamicStandardSetsKBIValueForDate(testDate.plusDays(5)) == 151
   }
}
