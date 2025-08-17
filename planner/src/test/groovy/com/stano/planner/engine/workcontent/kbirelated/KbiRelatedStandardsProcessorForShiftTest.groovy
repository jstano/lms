package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.WorkContent
import com.stano.planner.engine.entities.WorkContentLogArrayType
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionMinutesToBodiesConverter
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.MinMaxAdjuster
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

public class KbiRelatedStandardsProcessorForShiftTest extends Specification {


   void testFlowedStandardsProcessorForShift() {

      def generatorParameters = Mock(GeneratorParameters)
      def flowedResults = new KbiRelatedResults()
      def plannerModel = Mock(PlannerModel)
      generatorParameters.getPlannerModel() >> plannerModel
      plannerModel.getKbiRelatedResults() >> flowedResults

      def nonStaffRelatedStandardsProcessor = Mock(NonStaffRelatedStandardsProcessor)
      def distributionMinutesToBodiesConverter = Mock(DistributionMinutesToBodiesConverter)
      def minMaxAdjuster = Mock(MinMaxAdjuster)
      def staffStandardsProcessor = Mock(StaffStandardsProcessor)
      def workContentRecordCreator = Mock(WorkContentRecordCreator)
      def plannedShiftRecordCreator = Mock(PlannedShiftRecordCreator)
      def distributionAggregator = Mock(DistributionAggregator)
      def breakCalculator = Mock(BreakCalculator)
      def flowedStandardsProcessorForShift = new KbiRelatedStandardsProcessorForShift()
      flowedStandardsProcessorForShift.nonStaffRelatedStandardsProcessor = nonStaffRelatedStandardsProcessor
      flowedStandardsProcessorForShift.distributionMinutesToBodiesConverter = distributionMinutesToBodiesConverter
      flowedStandardsProcessorForShift.minMaxAdjuster = minMaxAdjuster
      flowedStandardsProcessorForShift.staffStandardsProcessor = staffStandardsProcessor
      flowedStandardsProcessorForShift.workContentRecordCreator = workContentRecordCreator
      flowedStandardsProcessorForShift.plannedShiftRecordCreator = plannedShiftRecordCreator
      flowedStandardsProcessorForShift.distributionAggregator = distributionAggregator
      flowedStandardsProcessorForShift.breakCalculator = breakCalculator

      def nonStaffDistItem = Mock(DistributionItem)
      def nonStaffBreakItem = Mock(DistributionItem)
      def staffDistItem = Mock(DistributionItem)
      def aggregatedNonStaffWorkAndBreakItem = Mock(DistributionItem)

      def nonStaffWork = [nonStaffDistItem]
      def aggregatedNonStaffWork = [nonStaffDistItem]
      def nonStaffBreaks = [nonStaffBreakItem]
      def aggregatedNonStaffWorkAndBreaks = [aggregatedNonStaffWorkAndBreakItem]
      def staffWork = [staffDistItem]
      def bodiesPerPeriod = []
      def adjustedBodiesPerPeriod = []
      def staffMinutesPerPeriod = []
      def nonStaffAndStaffMinutesPerPeriod = []
      def nonStaffAndStaffBreaks = []
      def nonStaffAndStaffTotalMinutesPerPeriod = []
      def nonStaffAndStaffBodiesPerPeriod = []
      def finalAdjustedBodiesPerPeriod = []

      def workContent1 = Mock(WorkContent)
      def workContent2 = Mock(WorkContent)
      def generatedWorkContent = [workContent1, workContent2]

      def plannedShift1 = Mock(PlannedShift)
      def plannedShift2 = Mock(PlannedShift)
      def plannedShift3 = Mock(PlannedShift)
      def plannedShift4 = Mock(PlannedShift)
      def generatedPlannedShifts = [plannedShift1, plannedShift2, plannedShift3, plannedShift4]

      def arrayTypes2NS = [WorkContentLogArrayType.NS_MIN, WorkContentLogArrayType.NS_MAX]

      //mocks for the processing of Non Staff Standards
      nonStaffRelatedStandardsProcessor.processNonStaffRelatedStandards(generatorParameters) >> nonStaffWork
      distributionAggregator.aggregate(generatorParameters, nonStaffWork) >> aggregatedNonStaffWork
      breakCalculator.handleBreaks(generatorParameters, aggregatedNonStaffWork) >> nonStaffBreaks
      distributionAggregator.aggregate(generatorParameters, nonStaffWork, nonStaffBreaks) >> aggregatedNonStaffWorkAndBreaks
      distributionMinutesToBodiesConverter.convert(generatorParameters, aggregatedNonStaffWorkAndBreaks) >> bodiesPerPeriod
      minMaxAdjuster.applyMinMaxValuesToList(bodiesPerPeriod, generatorParameters, arrayTypes2NS) >> adjustedBodiesPerPeriod

      // mocks for the processing of Staff Standards
      def nonStaffResults = Mock(NonStaffResults)
      nonStaffResults.getNonStaffWorkMinutesPerPeriod() >> nonStaffWork
      nonStaffResults.getNonStaffBodiesAfterBreaksApplied() >> adjustedBodiesPerPeriod
      def arrayTypes2Staff = [WorkContentLogArrayType.BODIES_MIN, WorkContentLogArrayType.BODIES_MAX]
      staffStandardsProcessor.processStaffRelatedStandards(generatorParameters, nonStaffResults.getNonStaffBodiesAfterBreaksApplied(), flowedResults) >> staffWork
      distributionAggregator.aggregate(generatorParameters, staffWork) >> staffMinutesPerPeriod

      // mocks for the final calculation
      distributionAggregator.aggregate(generatorParameters, nonStaffResults.getNonStaffWorkMinutesPerPeriod(), staffMinutesPerPeriod) >> nonStaffAndStaffMinutesPerPeriod
      breakCalculator.handleBreaks(generatorParameters, nonStaffAndStaffMinutesPerPeriod) >> nonStaffAndStaffBreaks
      distributionAggregator.aggregate(generatorParameters, nonStaffAndStaffMinutesPerPeriod, nonStaffAndStaffBreaks) >> nonStaffAndStaffTotalMinutesPerPeriod
      distributionMinutesToBodiesConverter.convert(generatorParameters, nonStaffAndStaffTotalMinutesPerPeriod) >> nonStaffAndStaffBodiesPerPeriod
      minMaxAdjuster.applyMinMaxValuesToList(nonStaffAndStaffBodiesPerPeriod, generatorParameters, arrayTypes2Staff) >> finalAdjustedBodiesPerPeriod

      workContentRecordCreator.create(finalAdjustedBodiesPerPeriod, generatorParameters) >> generatedWorkContent
      plannedShiftRecordCreator.createOrMatchExisting(finalAdjustedBodiesPerPeriod, generatorParameters) >> generatedPlannedShifts

      when:
      flowedStandardsProcessorForShift.processStandardsForShift(generatorParameters)

      then:
      def workContents = flowedResults.workContents
      def plannedShifts = flowedResults.plannedShifts

      workContents.size() == 2
      workContents.contains(workContent1)
      workContents.contains(workContent2)

      plannedShifts.size() == 4
      plannedShifts.contains(plannedShift1)
      plannedShifts.contains(plannedShift2)
      plannedShifts.contains(plannedShift3)
      plannedShifts.contains(plannedShift4)
   }
}
