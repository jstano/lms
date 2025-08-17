package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.DistributionMethod
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.NonFlowedDistributionMethod
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.WorkType
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.Distributor
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorFactory
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardsFilter
import spock.lang.Ignore
import spock.lang.Specification

import java.time.LocalDate

public class ShiftRelatedStandardsGeneratorTest extends Specification {

   def "testing without any shift related standards"() {
      def shiftRelatedStandardsGenerator = new ShiftRelatedStandardsGenerator();

      def shiftRelatedFilter = Mock(ShiftRelatedStandardsFilter)
      def workTotalMinutesCalculator = Mock(WorkTotalMinutesCalculator)
      def distributorFactory = Mock(DistributorFactory)

      shiftRelatedStandardsGenerator.shiftRelatedFilter = shiftRelatedFilter
      shiftRelatedStandardsGenerator.workTotalMinutesCalculator = workTotalMinutesCalculator
      shiftRelatedStandardsGenerator.distributorFactory = distributorFactory

      def plannerModel = Mock(PlannerModel)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def generatorParameters = Mock(GeneratorParameters)

      shiftRelatedFilter.filterStandardsForNonStaff(generatorParameters) >> []

      when:
      def results = shiftRelatedStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters)

      then:
      results.size() == 0
   }

   @Ignore
   def "test that non flowed standards total like work before distribution "() {
      def shiftRelatedStandardsGenerator = new ShiftRelatedStandardsGenerator();

      def shiftRelatedFilter = Mock(ShiftRelatedStandardsFilter)
      def workTotalMinutesCalculator = Mock(WorkTotalMinutesCalculator)
      def distributorFactory = Mock(DistributorFactory)

      shiftRelatedStandardsGenerator.shiftRelatedFilter = shiftRelatedFilter
      shiftRelatedStandardsGenerator.workTotalMinutesCalculator = workTotalMinutesCalculator
      shiftRelatedStandardsGenerator.distributorFactory = distributorFactory

      def plannerModel = Mock(PlannerModel)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def generatorParameters = Mock(GeneratorParameters)

      def kbi1 = Mock(KBI)
      def kbi2 = Mock(KBI)
      def kbi3 = Mock(KBI)
      def kbi4 = Mock(KBI)
      def kbi5 = Mock(KBI)
      def kbi6 = Mock(KBI)
      def kbi1Value = 100
      def kbi2Value = 200
      def kbi3Value = 300
      def kbi4Value = 400
      def kbi5Value = 500
      def kbi6Value = 600
      def shiftRelatedStandard1 = new ShiftRelatedStandard(
         kbi: kbi1,
         distributionMethod: DistributionMethod.NON_FLOWED,
         nonFlowedDistributionMethod: NonFlowedDistributionMethod.BEGINNING)

      def shiftRelatedStandard2 = new ShiftRelatedStandard(
         kbi: kbi2,
         distributionMethod: DistributionMethod.NON_FLOWED,
         nonFlowedDistributionMethod: NonFlowedDistributionMethod.BEGINNING)


      def shiftRelatedStandard3 = new ShiftRelatedStandard(
         kbi: kbi3,
         distributionMethod: DistributionMethod.NON_FLOWED,
         nonFlowedDistributionMethod: NonFlowedDistributionMethod.END)

      def shiftRelatedStandard4 = new ShiftRelatedStandard(
         kbi: kbi4,
         distributionMethod: DistributionMethod.NON_FLOWED,
         nonFlowedDistributionMethod: NonFlowedDistributionMethod.END)

      def shiftRelatedStandard5 = new ShiftRelatedStandard(kbi: kbi5, distributionMethod: DistributionMethod.FLOWED)
      def shiftRelatedStandard6 = new ShiftRelatedStandard(kbi: kbi6, distributionMethod: DistributionMethod.FLOWED, workType: WorkType.WEEKLY)


      plannerModel.getKbiValue(kbi1, shiftDate) >> kbi1Value
      plannerModel.getKbiValue(kbi2, shiftDate) >> kbi2Value
      plannerModel.getKbiValue(kbi3, shiftDate) >> kbi3Value
      plannerModel.getKbiValue(kbi4, shiftDate) >> kbi4Value
      plannerModel.getKbiValue(kbi5, shiftDate) >> kbi5Value
      plannerModel.getKbiValueForWeek(kbi6, shiftDate) >> kbi6Value

      shiftRelatedFilter.filterStandardsForNonStaff(
         generatorParameters) >> [shiftRelatedStandard1, shiftRelatedStandard2, shiftRelatedStandard3, shiftRelatedStandard4, shiftRelatedStandard5, shiftRelatedStandard6]

      def workTotal1 = 150
      def workTotal2 = 250
      def workTotal3 = 350
      def workTotal4 = 450
      def workTotal5 = 550
      def workTotal6 = 650
      workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard1, kbi1Value, shiftDate, generatorParameters, plannerModel) >> workTotal1
      workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard2, kbi2Value, shiftDate, generatorParameters, plannerModel) >> workTotal2
      workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard3, kbi3Value, shiftDate, generatorParameters, plannerModel) >> workTotal3
      workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard4, kbi4Value, shiftDate, generatorParameters, plannerModel) >> workTotal4
      workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard5, kbi5Value, shiftDate, generatorParameters, plannerModel) >> workTotal5
      workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard6, kbi6Value, shiftDate, generatorParameters, plannerModel) >> workTotal6

      def array1_2 = [1, 2]
      def array3_4 = [3, 4]
      def array5 = [5, 5]
      def array6 = [6, 6]

      def distributor = Mock(Distributor)

      distributorFactory.getNonFlowedDistributor(NonFlowedDistributionMethod.BEGINNING) >> distributor
      distributorFactory.getNonFlowedDistributor(NonFlowedDistributionMethod.END) >> distributor

      distributorFactory.getDistributor(shiftRelatedStandard5) >> distributor
      distributorFactory.getDistributor(shiftRelatedStandard6) >> distributor


      distributor.distribute(workTotal1 + workTotal2, null, generatorParameters) >> array1_2
      distributor.distribute(workTotal3 + workTotal4, null, generatorParameters) >> array3_4
      distributor.distribute(workTotal5, shiftRelatedStandard5, generatorParameters) >> array5
      distributor.distribute(workTotal6, shiftRelatedStandard6, generatorParameters) >> array6

      when:
      def results = shiftRelatedStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters)

      then:
      results.size() == 4
      results.contains(array1_2)
      results.contains(array3_4)
      results.contains(array5)
      results.contains(array6)
   }

}
