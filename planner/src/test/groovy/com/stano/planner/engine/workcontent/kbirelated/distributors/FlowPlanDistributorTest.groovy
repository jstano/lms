package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.FlowPatternDataProvider
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class FlowPlanDistributorTest extends Specification {

   def "should return a distribution list with all zeros when there are no flow pattern periods"() {

      def startDateTime = LocalDateTime.of(2016, 8, 21, 8, 0)
      def endDateTime = LocalDateTime.of(2016, 8, 21, 16, 0)
      def shiftDateRange = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, 30)

      def shiftRelatedStandard = Mock(ShiftRelatedStandard)

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDateRange() >> shiftDateRange

      def distributionItemList = []

      def distributionItemListCreator = Mock(DistributionItemListCreator)
      distributionItemListCreator.createArray(generatorParameters) >> distributionItemList

      def flowPatternDataProvider = Mock(FlowPatternDataProvider)
      flowPatternDataProvider.getFlowPatternData(generatorParameters, shiftRelatedStandard) >> null

      def flowPlanDistributor = new FlowPlanDistributor()
      flowPlanDistributor.distributionItemListCreator = distributionItemListCreator
      flowPlanDistributor.flowPatternDataProvider = flowPatternDataProvider

      expect:
      flowPlanDistributor.distribute(480, shiftRelatedStandard, generatorParameters) == distributionItemList
   }

   def "should distribute the work including the retention"() {

      def startDateTime = LocalDateTime.of(2016, 8, 21, 8, 0)
      def endDateTime = LocalDateTime.of(2016, 8, 21, 10, 0)
      def shiftDateRange = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, 30)
      def kbi = Mock(KBI)
      def workInMinutes = 100

      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getKbi() >> kbi
      shiftRelatedStandard.isIgnoreRetention() >> false

      def plannerModel = Mock(PlannerModel)

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDateRange() >> shiftDateRange
      generatorParameters.getPlannerModel() >> plannerModel

      def distributionItemList = createDistributionList()
      def flowPatternPeriods = createDistributionList()
      flowPatternPeriods.get(16).valuePerPeriod = 10.0
      flowPatternPeriods.get(17).valuePerPeriod = 40.0
      flowPatternPeriods.get(18).valuePerPeriod = 20.0
      flowPatternPeriods.get(19).valuePerPeriod = 5.0

      def flowPatternPeriodsWithRetention = createDistributionList()
      flowPatternPeriodsWithRetention.get(16).valuePerPeriod = 10.0
      flowPatternPeriodsWithRetention.get(17).valuePerPeriod = 50.0
      flowPatternPeriodsWithRetention.get(18).valuePerPeriod = 60.0
      flowPatternPeriodsWithRetention.get(19).valuePerPeriod = 25.0

      def flowPatternPeriodsWithCapacity = createDistributionList()
      flowPatternPeriodsWithCapacity.get(16).valuePerPeriod = 10.0
      flowPatternPeriodsWithCapacity.get(17).valuePerPeriod = 50.0
      flowPatternPeriodsWithCapacity.get(18).valuePerPeriod = 50.0
      flowPatternPeriodsWithCapacity.get(19).valuePerPeriod = 35.0

      def distributionItemListCreator = Mock(DistributionItemListCreator)
      distributionItemListCreator.createArray(generatorParameters) >> distributionItemList

      def flowPatternDataProvider = Mock(FlowPatternDataProvider)
      flowPatternDataProvider.getFlowPatternData(generatorParameters, shiftRelatedStandard) >> flowPatternPeriods

      def flowPlanRetentionDistributor = Mock(FlowPlanRetentionDistributor)
      flowPlanRetentionDistributor.applyRetentionToList(flowPatternPeriods, plannerModel, kbi, 30) >> flowPatternPeriodsWithRetention

      Mock(FlowPlanCapacityDistributor) {
         applyCapacityToList({ it.contains('') }, _, _) >> []
      }

      def flowPlanCapacityDistributor = Mock(FlowPlanCapacityDistributor)
      flowPlanCapacityDistributor.applyCapacityToList({isDistributionListValid(it)}, plannerModel, kbi, workInMinutes, shiftDateRange) >> flowPatternPeriodsWithCapacity

      def flowPlanDistributor = new FlowPlanDistributor()
      flowPlanDistributor.distributionItemListCreator = distributionItemListCreator
      flowPlanDistributor.flowPatternDataProvider = flowPatternDataProvider
      flowPlanDistributor.flowPlanRetentionDistributor = flowPlanRetentionDistributor
      flowPlanDistributor.flowPlanCapacityDistributor = flowPlanCapacityDistributor

      when:
      def results = flowPlanDistributor.distribute(workInMinutes, shiftRelatedStandard, generatorParameters)

      then:
      results.get(16).valuePerPeriod == 10.0
      results.get(17).valuePerPeriod == 50.0
      results.get(18).valuePerPeriod == 50.0
      results.get(19).valuePerPeriod == 35.0
   }

   private List<DistributionItem> createDistributionList() {

      List<DistributionItem> items = new ArrayList<>()
      LocalDateTime dateTime = LocalDateTime.of(2016, 8, 21, 0, 0)
      for (int period = 0; period < 96; period++) {
         items.add(new DistributionItem(period, dateTime, 0.0))
         dateTime = dateTime.plusMinutes(30)
      }
      return items
   }

   def isDistributionListValid(di) {
      return di[16].valuePerPeriod == 10 && di[17].valuePerPeriod == 50 && di[18].valuePerPeriod == 60 && di[19].valuePerPeriod == 25
   }
}
