package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.InheritedPlannerSettings
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.WorkContent
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter
import com.unifocus.framework.daterange.ArbitraryDateRange
import spock.lang.Specification

import java.time.LocalDate

public class KbiRelatedStandardsProcessorTest extends Specification {


      def startDate = LocalDate.of(2013, 1, 1)
      def endDate = LocalDate.of(2013, 1, 2)
      def standardSet = new StandardSet()
      def dateRange = ArbitraryDateRange.of(startDate, endDate)
      def assignment = new Assignment()
      def kbiRelatedResults = new KbiRelatedResults()
      def plannerModel = new PlannerModel(dates: dateRange, standardSet: standardSet, kbiRelatedResults: kbiRelatedResults)
      def plannerSettings = new InheritedPlannerSettings()

      def wc1 = new WorkContent()
      def wc2 = new WorkContent()

      def ps1 = new PlannedShift()
      def ps2 = new PlannedShift()
      def ps3 = new PlannedShift()
      def ps4 = new PlannedShift()

      def effectiveDateFilter = Mock(EffectiveDateFilter) {
         getEffectiveDates(plannerSettings, dateRange) >> [startDate, endDate]
      }
      def flowedStandardsProcessorForDate = Mock(KbiRelatedStandardsProcessorForDate)

      def flowedStandardsProcessor = new KbiRelatedStandardsProcessor()

   def setup() {
      flowedStandardsProcessor.effectiveDateFilter = effectiveDateFilter
      flowedStandardsProcessor.kbiRelatedStandardsProcessorForDate = flowedStandardsProcessorForDate

      flowedStandardsProcessorForDate.processStandardsForDate(*_) >> { args ->
         assert args.size() == 5
         assert args[0] == assignment
         assert args[1] == plannerModel
         assert args[2] == plannerSettings
         assert dateRange.containsDate(args[3])
         assert args[4] == standardSet
         if (args[3] == startDate) {
            plannerModel.kbiRelatedResults.workContents << wc1

            plannerModel.kbiRelatedResults.plannedShifts << ps1
            plannerModel.kbiRelatedResults.plannedShifts << ps2
         }
         else {
            plannerModel.kbiRelatedResults.workContents << wc2

            plannerModel.kbiRelatedResults.plannedShifts << ps3
            plannerModel.kbiRelatedResults.plannedShifts << ps4
         }
      }
   }

   def 'test processor processes all effective dates' () {

      when:
      flowedStandardsProcessor.processShiftDates(assignment, plannerModel, plannerSettings)

      then:
      plannerModel.kbiRelatedResults.plannedShifts.size() == 4
      plannerModel.kbiRelatedResults.plannedShifts.contains(ps1)
      plannerModel.kbiRelatedResults.plannedShifts.contains(ps2)
      plannerModel.kbiRelatedResults.plannedShifts.contains(ps3)
      plannerModel.kbiRelatedResults.plannedShifts.contains(ps4)

      plannerModel.kbiRelatedResults.workContents.size() == 2
      plannerModel.kbiRelatedResults.workContents.contains(wc1)
      plannerModel.kbiRelatedResults.workContents.contains(wc2)
   }

   def 'test processor processes a single dates' () {

      when:
      flowedStandardsProcessor.processSingleShiftDate(assignment, endDate, plannerModel, plannerSettings)

      then:
      plannerModel.kbiRelatedResults.plannedShifts.size() == 2
      plannerModel.kbiRelatedResults.plannedShifts.contains(ps3)
      plannerModel.kbiRelatedResults.plannedShifts.contains(ps4)

      plannerModel.kbiRelatedResults.workContents.size() == 1
      plannerModel.kbiRelatedResults.workContents.contains(wc2)
   }
}
