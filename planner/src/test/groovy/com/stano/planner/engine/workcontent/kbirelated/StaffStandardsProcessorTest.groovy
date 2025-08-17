package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

public class StaffStandardsProcessorTest extends Specification {

   void testProcessStaffRelatedStandards() {

      def generatorParameters = Mock(GeneratorParameters)
      def bodiesPerPeriod = []

      def plannedShiftRecordCreator = Mock(PlannedShiftRecordCreator)
      def staffGenerator = Mock(StaffGenerator)
      def flowedResults = Mock(KbiRelatedResults)

      def distributionItem1 = Mock(DistributionItem)
      def distributionItem2 = Mock(DistributionItem)
      def distributionItems = [distributionItem1, distributionItem2]

      def plannedShifts = [new PlannedShift(shiftType: PlanType.FORECAST), new PlannedShift(shiftType: PlanType.FORECAST), new PlannedShift(shiftType: PlanType.ORIGINAL), new PlannedShift(shiftType: PlanType.ORIGINAL)]
      def numberOfPlannedShiftsToCalculateStaffStandardFor = 2
      plannedShiftRecordCreator.createDoNotAttemptToMatchExisting(bodiesPerPeriod, generatorParameters) >> plannedShifts
      staffGenerator.handleStaffWork(generatorParameters, numberOfPlannedShiftsToCalculateStaffStandardFor, flowedResults) >> distributionItems

      def staffStandardsProcessor = new StaffStandardsProcessor()
      staffStandardsProcessor.plannedShiftRecordCreator = plannedShiftRecordCreator
      staffStandardsProcessor.staffGenerator = staffGenerator

      when:
      def results = staffStandardsProcessor.processStaffRelatedStandards(generatorParameters, bodiesPerPeriod, flowedResults)

      then:
      results.size() == 2
      results.contains(distributionItem1)
      results.contains(distributionItem2)
   }
}
