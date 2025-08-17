package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.FlowPlan
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.WorkContentLogDetail
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class FlowPatternDataProviderTest extends Specification {

   def "should return null if the shiftRelatedStandard does not have a flow plan attached"() {

      def kbi = Mock(KBI)
      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getKbi() >> kbi

      def plannerModel = Mock(PlannerModel)
      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getPlannerModel() >> plannerModel

      def flowPlanProvider = Mock(FlowPlanProvider)
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) >> null

      def flowPatternDataProvider = new FlowPatternDataProvider(flowPlanProvider, Mock(FlowPatternToDistributionFactory), Mock(FlowPatternsProvider))

      when:
      def flowPatternData = flowPatternDataProvider.getFlowPatternData(generatorParameters, shiftRelatedStandard)

      then:
      flowPatternData == null
   }

   def "should return null if the attached flowPlan doesn't have a flowPattern for the date being generated"() {

      def shiftDate = LocalDate.of(2016, 8, 21)
      def flowPlan = Mock(FlowPlan)
      def plannerModel = Mock(PlannerModel)
      def kbi = new KBI()

      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi)

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getPlannerModel() >> plannerModel

      def flowPlanProvider = Mock(FlowPlanProvider)
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) >> flowPlan

      def flowPatternsProvider = Mock(FlowPatternsProvider)
      flowPatternsProvider.getFlowPatterns(plannerModel, flowPlan, kbi, shiftDate) >> new FlowPatterns(Optional.empty(), null, Optional.empty(), null)

      def flowPatternDataProvider = new FlowPatternDataProvider(flowPlanProvider, Mock(FlowPatternToDistributionFactory), flowPatternsProvider)

      when:
      def flowPatternData = flowPatternDataProvider.getFlowPatternData(generatorParameters, shiftRelatedStandard)

      then:
      flowPatternData == null
   }

   def "should return the flowPattern for the date being generated plus the data for the next day's flowPattern"() {

      def shiftDate = LocalDate.of(2016, 8, 21)
      def startDateTime = LocalDateTime.of(2016, 8, 21, 8, 0)
      def endDateTime = LocalDateTime.of(2016, 8, 21, 16, 0)
      def periodLength = 30
      def shiftDateRange = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, periodLength)

      def flowPlan = Mock(FlowPlan)
      def flowPattern = Mock(FlowPattern)
      def flowPatternNextDay = Mock(FlowPattern)

      flowPlan.getFlowPatternByDate(shiftDate) >> flowPattern
      flowPlan.getFlowPatternByDate(shiftDate.plusDays(1)) >> flowPatternNextDay

      def kbi = new KBI()
      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi)

      def property = Mock(Property)
      property.isUseActualFlowsForStandardHours() >> false

      def plannerModel = Mock(PlannerModel)
      plannerModel.getPlannerMode() >> plannerMode
      plannerModel.getProperty() >> property
      plannerModel.getCurrentWorkLogDetail() >> Mock(WorkContentLogDetail)

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> periodLength

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getShiftDateRange() >> shiftDateRange
      generatorParameters.getPlannerSettings() >> plannerSettings

      def flowPatternToDistributionFactory = Mock(FlowPatternToDistributionFactory)
      flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, shiftDateRange) >> createDistributionItems(shiftDate, 1.0)
      flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPatternNextDay, shiftDateRange) >> createDistributionItems(shiftDate, 2.0)

      def flowPlanProvider = Mock(FlowPlanProvider)
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) >> flowPlan
      def flowPatternsProvider = Mock(FlowPatternsProvider)
      flowPatternsProvider.getFlowPatterns(plannerModel, flowPlan, shiftRelatedStandard.getKbi(), shiftDate) >> new FlowPatterns(Optional.of(flowPattern), null, Optional.of(flowPatternNextDay), null)

      def flowPatternDataProvider = new FlowPatternDataProvider(flowPlanProvider, flowPatternToDistributionFactory, flowPatternsProvider)

      when:
      def flowPatternData = flowPatternDataProvider.getFlowPatternData(generatorParameters, shiftRelatedStandard)

      then:
      flowPatternData.size() == 96
      flowPatternData[0..47].collect { it.valuePerPeriod }.sum() == 48.0
      flowPatternData[0..47].collect { it.period }.sum() == 1128
      flowPatternData[48..95].collect { it.valuePerPeriod }.sum() == 96.0
      flowPatternData[48..95].collect { it.period }.sum() == 3432

      where:
      plannerMode << [PlannerMode.PROJECTED, PlannerMode.STANDARD]
   }

   def "should return the flowPattern for the date being generated plus zeros for the 2nd day when the 2nd day doesn't have a flowPattern"() {

      def shiftDate = LocalDate.of(2016, 8, 21)
      def startDateTime = LocalDateTime.of(2016, 8, 21, 8, 0)
      def endDateTime = LocalDateTime.of(2016, 8, 21, 16, 0)
      def periodLength = 30
      def shiftDateRange = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, periodLength)

      def flowPattern = Mock(FlowPattern)
      def flowPlan = Mock(FlowPlan)

      def kbi = new KBI()
      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi)

      def property = Mock(Property)
      property.isUseActualFlowsForStandardHours() >> false

      def plannerModel = Mock(PlannerModel)
      plannerModel.getPlannerMode() >> plannerMode
      plannerModel.getProperty() >> property
      plannerModel.getCurrentWorkLogDetail() >> Mock(WorkContentLogDetail)

      def plannerSettings = Mock(PlannerSettings)
      plannerSettings.getPeriodLength() >> periodLength

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getShiftDateRange() >> shiftDateRange
      generatorParameters.getPlannerSettings() >> plannerSettings

      def flowPatternToDistributionFactory = Mock(FlowPatternToDistributionFactory)
      flowPatternToDistributionFactory.convertFlowPatternToDistributionItemList(flowPattern, shiftDateRange) >> createDistributionItems(shiftDate, 1.0)

      def flowPlanProvider = Mock(FlowPlanProvider)
      flowPlanProvider.getFlowPlan(generatorParameters, shiftRelatedStandard) >> flowPlan

      def flowPatternsProvider = Mock(FlowPatternsProvider)
      flowPatternsProvider.getFlowPatterns(plannerModel, flowPlan, shiftRelatedStandard.getKbi(), shiftDate) >> new FlowPatterns(Optional.of(flowPattern), null, Optional.empty(), null)

      def flowPatternDataProvider = new FlowPatternDataProvider(flowPlanProvider, flowPatternToDistributionFactory, flowPatternsProvider)

      when:
      def flowPatternData = flowPatternDataProvider.getFlowPatternData(generatorParameters, shiftRelatedStandard)

      then:
      flowPatternData.size() == 96
      flowPatternData[0..47].collect { it.valuePerPeriod }.sum() == 48.0
      flowPatternData[0..47].collect { it.period }.sum() == 1128
      flowPatternData[48..95].collect { it.valuePerPeriod }.sum() == 0.0
      flowPatternData[48..95].collect { it.period }.sum() == 3432

      where:
      plannerMode << [PlannerMode.PROJECTED, PlannerMode.STANDARD]
   }

   private List<DistributionItem> createDistributionItems(LocalDate date, double value) {

      List<DistributionItem> distributionItems = new ArrayList<>()
      LocalDateTime dateTime = date.toLocalDateTime(LocalTime.MIDNIGHT)
      for (int i = 0; i < 48; i++) {
         distributionItems.add(new DistributionItem(i, dateTime, value))
         dateTime = dateTime.plusMinutes(30)
      }
      return distributionItems
   }
}
