package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

import java.time.LocalDate

public class NonStaffRelatedStandardsProcessorTest extends Specification {

   void testProcessNonStaffRelatedStandards() {

      def shiftDate = LocalDate.of(2013, 1, 1)
      def plannerModel = Mock(PlannerModel)

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getShiftDate() >> shiftDate

      def shiftRelatedStandardsGenerator = Mock(ShiftRelatedStandardsGenerator)
      def spreadStandardsGenerator = Mock(SpreadStandardsGenerator)
      def recurringTaskStandardsGenerator = Mock(RecurringStandardsGenerator)

      def distributionItem1 = Mock(DistributionItem)
      def distributionItem2 = Mock(DistributionItem)
      def distributionItem3 = Mock(DistributionItem)

      shiftRelatedStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters) >> [[distributionItem1]]
      spreadStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters) >> [[distributionItem2]]
      recurringTaskStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters) >> [distributionItem3]

      def nonStaffRelatedStandardsProcessor = new NonStaffRelatedStandardsProcessor()
      nonStaffRelatedStandardsProcessor.shiftRelatedStandardsGenerator = shiftRelatedStandardsGenerator
      nonStaffRelatedStandardsProcessor.spreadStandardsGenerator = spreadStandardsGenerator
      nonStaffRelatedStandardsProcessor.recurringStandardsGenerator = recurringTaskStandardsGenerator

      when:
      def results = nonStaffRelatedStandardsProcessor.processNonStaffRelatedStandards(generatorParameters)

      then:
      results.size() == 3
      results.containsAll([[distributionItem1], [distributionItem2], [distributionItem3]])
   }
}
