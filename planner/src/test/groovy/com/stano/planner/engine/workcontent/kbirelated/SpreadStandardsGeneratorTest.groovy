package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.SpreadStandard
import com.stano.planner.engine.entities.SpreadStandardType
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ForecastStructure
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

import java.time.LocalDate

public class SpreadStandardsGeneratorTest extends Specification {

   def "test generate"() {
      def spreadStandardsGenerator = new SpreadStandardsGenerator()
      def spreadStandardsProcessor = Mock(FixedSpreadStandardsProcessor)
      spreadStandardsGenerator.fixedSpreadStandardsProcessor = spreadStandardsProcessor

      def kbi = Mock(KBI)
      def kbiValue = 100
      def plannerModel = Mock(PlannerModel)
      def shiftDate = LocalDate.of(2013, 10, 05)
      def generatorParameters = Mock(GeneratorParameters)
      def forecastStructure = Mock(ForecastStructure)
      forecastStructure.kbiIsOpen(kbi, _, shiftDate, kbiValue,) >> true

      def standardSet1 = new StandardSet()
      def standardSet2 = new StandardSet()

      def assignmentShift1 = new AssignmentShift(id: 101)
      def assignmentShift2 = new AssignmentShift(id: 102)
      generatorParameters.getAssignmentShift() >> assignmentShift1
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getShiftDate() >> shiftDate

      plannerModel.getStandardSet() >> standardSet2
      plannerModel.getKbiValue(kbi, shiftDate) >> kbiValue
      plannerModel.getForecastStructure() >> forecastStructure

      def spreadStandard1 = new SpreadStandard(standardSet: standardSet1, spreadStandardType: SpreadStandardType.FIXED, assignmentShift: assignmentShift1, kbi: kbi)
      def spreadStandard2 = new SpreadStandard(standardSet: standardSet1, spreadStandardType: SpreadStandardType.FIXED, assignmentShift: assignmentShift1, kbi: kbi)
      def spreadStandard3 = new SpreadStandard(standardSet: standardSet1, spreadStandardType: SpreadStandardType.FIXED, assignmentShift: assignmentShift1, kbi: kbi)
      def spreadStandard4 = new SpreadStandard(standardSet: standardSet2, spreadStandardType: SpreadStandardType.FIXED, assignmentShift: assignmentShift1, kbi: kbi)
      def spreadStandard5 = new SpreadStandard(standardSet: standardSet2, spreadStandardType: SpreadStandardType.FIXED, assignmentShift: assignmentShift1, kbi: kbi)
      def spreadStandard6 = new SpreadStandard(standardSet: standardSet2, spreadStandardType: SpreadStandardType.FIXED, assignmentShift: assignmentShift1, kbi: kbi)
      def spreadStandard7 = new SpreadStandard(standardSet: standardSet2, spreadStandardType: SpreadStandardType.FIXED, assignmentShift: assignmentShift2, kbi: kbi)

      def spreadArray1 = [1, 2]
      def spreadArray2 = [3, 4]
      def spreadArray3 = [5, 6]
      def spreadArray4 = [7, 8]

      def assignment = new Assignment()
      assignment.spreadStandards.addAll([spreadStandard1, spreadStandard2, spreadStandard3, spreadStandard4, spreadStandard5, spreadStandard6, spreadStandard7])
      generatorParameters.getAssignment() >> assignment

      spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard1) >> spreadArray1
      spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard2) >> spreadArray2
      spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard3) >> null
      spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard4) >> spreadArray3
      spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard5) >> spreadArray4
      spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard6) >> null
      spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard7) >> spreadArray1

      when:
      def distributorResults = spreadStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters)

//      then:
//      0 * plannerModel.createNewWorkContentLogDetail(spreadStandard1)
//      0 * plannerModel.createNewWorkContentLogDetail(spreadStandard2)
//      0 * plannerModel.createNewWorkContentLogDetail(spreadStandard3)
//      1 * plannerModel.createNewWorkContentLogDetail(spreadStandard4)
//      1 * plannerModel.createNewWorkContentLogDetail(spreadStandard5)
//      0 * plannerModel.createNewWorkContentLogDetail(spreadStandard6)
//      0 * plannerModel.createNewWorkContentLogDetail(spreadStandard7)

      then:
      distributorResults.size() == 2
      distributorResults[0] == spreadArray3
      distributorResults[1] == spreadArray4
   }
}
