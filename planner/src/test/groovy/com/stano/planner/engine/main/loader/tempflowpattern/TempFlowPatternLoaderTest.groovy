package com.stano.planner.engine.main.loader.tempflowpattern

import com.stano.planner.engine.main.PlannerModel
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.repositories.TempFlowPatternDAO
import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.TempFlowPattern
import java.time.LocalDate
import spock.lang.Specification

class TempFlowPatternLoaderTest extends Specification {

   def "should load the map of tempflowpatterns from the DB. " () {
      def testDate = LocalDate.of()
      def kbi1 = new KBI(id:101)
      def kbi2 = new KBI(id:102)
      def flowPattern1 = new FlowPattern()
      def flowPattern2 = new FlowPattern()
      def flowPattern3 = new FlowPattern()
      def flowPattern4 = new FlowPattern()
      def testDateRange = ArbitraryDateRange.of(testDate.minusDays(1), testDate.plusDays(4))
      def plannerModel = new PlannerModel()
      plannerModel.setDates(testDateRange)
      plannerModel.setKbiMap([(kbi1): [null: null], (kbi2): [null: null]])


      def tempFlowPatterns = [new TempFlowPattern(kbi: kbi1,  date: testDate, flowPattern: flowPattern1),
                              new TempFlowPattern(kbi: kbi1,  date: testDate.plusDays(1), flowPattern: flowPattern2),
                              new TempFlowPattern(kbi: kbi2,  date: testDate.plusDays(1), flowPattern: flowPattern3),
                              new TempFlowPattern(kbi: kbi2,  date: testDate.plusDays(2), flowPattern: flowPattern1),
                              new TempFlowPattern(kbi: kbi2,  date: testDate.plusDays(3), flowPattern: flowPattern4),
      ]

      def dao = Mock(TempFlowPatternDAO)
      dao.getTempFlowPatternsForKBIIdsAndDateRange([kbi1.getID(), kbi2.getID()], testDateRange) >> tempFlowPatterns

      def tempFlowPlanLoader = new TempFlowPatternLoader()
      tempFlowPlanLoader.tempFlowPatternDAO = dao

      when:
      tempFlowPlanLoader.load(plannerModel)

      then:
      plannerModel.tempFlowPatternsByKBIId.size() == 2
      plannerModel.tempFlowPatternsByKBIId.get(kbi1.getID()).size() == 2
      plannerModel.tempFlowPatternsByKBIId.get(kbi1.getID()).get(testDate) == flowPattern1
      plannerModel.tempFlowPatternsByKBIId.get(kbi1.getID()).get(testDate.plusDays(1)) == flowPattern2
      plannerModel.tempFlowPatternsByKBIId.get(kbi2.getID()).size() == 3
      plannerModel.tempFlowPatternsByKBIId.get(kbi2.getID()).get(testDate.plusDays(1)) == flowPattern3
      plannerModel.tempFlowPatternsByKBIId.get(kbi2.getID()).get(testDate.plusDays(2)) == flowPattern1
      plannerModel.tempFlowPatternsByKBIId.get(kbi2.getID()).get(testDate.plusDays(3)) == flowPattern4
   }

}

