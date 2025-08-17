package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.FlowPlan
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ActualFlowPatterns
import spock.lang.Specification

import static com.stano.planner.engine.entities.PlannerMode.PROJECTED
import static com.stano.planner.engine.entities.PlannerMode.STANDARD
import static com.stano.planner.testutils.DateTimeTestUtils.ld

class FlowPatternsProviderTest extends Specification {

   static def kbi1 = new KBI()
   static def kbi2 = new KBI()
   static def sunFlowPattern = new FlowPattern(id: 101, name: "Sun")
   static def monFlowPattern = new FlowPattern(id: 102, name: "Mon")
   static def tueFlowPattern = new FlowPattern(id: 103, name: "Tue")
   static def wedFlowPattern = new FlowPattern(id: 104, name: "Wed")
   static def thuFlowPattern = new FlowPattern(id: 105, name: "Thu")
   static def friFlowPattern = new FlowPattern(id: 106, name: "Fri")
   static def satFlowPattern = new FlowPattern(id: 107, name: "Sat")
   static def tempFlowPattern = new FlowPattern(name: "Temp")
   static def actualFlowPattern = new FlowPattern(name: "Actual")
   static def flowPlan1 = new FlowPlan(sunFlowPattern: sunFlowPattern, monFlowPattern: monFlowPattern, tueFlowPattern: tueFlowPattern, wedFlowPattern: wedFlowPattern,
                                       thuFlowPattern: thuFlowPattern, friFlowPattern: friFlowPattern, satFlowPattern: satFlowPattern)
   static def flowPlan2 = new FlowPlan(sunFlowPattern: sunFlowPattern, monFlowPattern: monFlowPattern, tueFlowPattern: tueFlowPattern, wedFlowPattern: null,
                                       thuFlowPattern: thuFlowPattern, friFlowPattern: friFlowPattern, satFlowPattern: satFlowPattern)
   static def srs1 = new ShiftRelatedStandard(kbi: kbi1, flowPlan: flowPlan1)
   static def srs2 = new ShiftRelatedStandard(kbi: kbi2, flowPlan: flowPlan2)

   def "Should get the correct flow patterns for the Flow Plan, KBI, Shift Date and Planner Mode"() {

      def property = Mock(Property) { isUseActualFlowsForStandardHours() >> useActual }

      def plannerModel = Mock(PlannerModel)
      plannerModel.getProperty() >> property
      plannerModel.getPlannerMode() >> mode
      plannerModel.getActualFlowPatterns() >> new ActualFlowPatterns([103: [(ld(2016, 7, 12)): actualFlowPattern]])
      plannerModel.getTempFlowPatternForKBIAndDate(kbi2, ld(2016, 7, 12)) >> Optional.of(tempFlowPattern)
      plannerModel.getTempFlowPatternForKBIAndDate(_, _) >> Optional.empty()
      def provider = new FlowPatternsProvider()
      when:
      def result = provider.getFlowPatterns(plannerModel, flowPlan, kbi, shiftDate)

      then:

      result.getFlowPattern() == expectedToday
      result.flowPatternIdUsedForActualData == expectedTodayActualFPId
      result.nextDayFlowPattern == expectedTomorrow
      result.getFlowPatternIdUsedForNextDayActualData() == expectedTomorrowActualFPId

      where:
      shiftDate       | flowPlan  | kbi  | mode      | useActual | expectedToday                  | expectedTomorrow               | expectedTodayActualFPId | expectedTomorrowActualFPId
      ld(2016, 7, 10) | flowPlan1 | kbi1 | PROJECTED | false     | Optional.of(sunFlowPattern)    | Optional.of(monFlowPattern)    | null                    | null
      ld(2016, 7, 11) | flowPlan1 | kbi1 | PROJECTED | false     | Optional.of(monFlowPattern)    | Optional.of(tueFlowPattern)    | null                    | null
      ld(2016, 7, 12) | flowPlan1 | kbi1 | PROJECTED | false     | Optional.of(tueFlowPattern)    | Optional.of(wedFlowPattern)    | null                    | null
      ld(2016, 7, 13) | flowPlan1 | kbi1 | PROJECTED | false     | Optional.of(wedFlowPattern)    | Optional.of(thuFlowPattern)    | null                    | null
      ld(2016, 7, 14) | flowPlan1 | kbi1 | PROJECTED | false     | Optional.of(thuFlowPattern)    | Optional.of(friFlowPattern)    | null                    | null
      ld(2016, 7, 15) | flowPlan1 | kbi1 | PROJECTED | false     | Optional.of(friFlowPattern)    | Optional.of(satFlowPattern)    | null                    | null
      ld(2016, 7, 16) | flowPlan1 | kbi1 | PROJECTED | false     | Optional.of(satFlowPattern)    | Optional.of(sunFlowPattern)    | null                    | null
      ld(2016, 7, 12) | flowPlan2 | kbi2 | PROJECTED | false     | Optional.of(tempFlowPattern)   | Optional.empty()               | null                    | null
      ld(2016, 7, 13) | flowPlan2 | kbi2 | PROJECTED | false     | Optional.empty()               | Optional.of(thuFlowPattern)    | null                    | null
      ld(2016, 7, 11) | flowPlan1 | kbi1 | STANDARD  | true      | Optional.of(monFlowPattern)    | Optional.of(actualFlowPattern) | null                    | tueFlowPattern.getID()
      ld(2016, 7, 12) | flowPlan1 | kbi1 | STANDARD  | true      | Optional.of(actualFlowPattern) | Optional.of(wedFlowPattern)    | tueFlowPattern.getID()  | null
      ld(2016, 7, 11) | flowPlan1 | kbi1 | STANDARD  | false     | Optional.of(monFlowPattern)    | Optional.of(tueFlowPattern)    | null                    | null
      ld(2016, 7, 12) | flowPlan1 | kbi1 | STANDARD  | false     | Optional.of(tueFlowPattern)    | Optional.of(wedFlowPattern)    | null                    | null
      ld(2016, 7, 11) | flowPlan2 | kbi2 | STANDARD  | true      | Optional.of(monFlowPattern)    | Optional.of(actualFlowPattern) | null                    | tueFlowPattern.getID()
      ld(2016, 7, 11) | flowPlan2 | kbi2 | STANDARD  | false     | Optional.of(monFlowPattern)    | Optional.of(tempFlowPattern)   | null                    | null
      ld(2016, 7, 12) | flowPlan2 | kbi2 | STANDARD  | true      | Optional.of(actualFlowPattern) | Optional.empty()               | tueFlowPattern.getID()  | null
      ld(2016, 7, 12) | flowPlan2 | kbi2 | STANDARD  | false     | Optional.of(tempFlowPattern)   | Optional.empty()               | null                    | null
   }


}
