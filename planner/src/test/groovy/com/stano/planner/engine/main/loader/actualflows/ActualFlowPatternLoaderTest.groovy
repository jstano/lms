package com.stano.planner.engine.main.loader.actualflows

import com.stano.planner.engine.main.PlannerModel
import com.unifocus.framework.numbers.Numbers
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.repositories.FlowPatternActualDAO
import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.FlowPatternActual
import com.stano.planner.engine.entities.Property
import java.time.LocalDate
import spock.lang.Specification

class ActualFlowPatternLoaderTest extends Specification {

   def "loads the planner model correctly"() {

      given: "a planner model with the dates and property set"
      def property = new Property(id:101, useActualFlowsForStandardHours: true)
      def plannerModel = new PlannerModel(property: property, dates: new ArbitraryDateRange(LocalDate.of(2015, 9, 14),
                                                                                                        LocalDate.of(2015, 9, 27)),
                                          plannerMode: PlannerMode.STANDARD)

      and: "a number of actual flow patterns"
      def fp1 = new FlowPattern(id: 1001, property: property, name: "test")
      def fp2 = new FlowPattern(id: 1002, property: property, name: "test1")
      def fpas = buildFP1_9_14(fp1)
      fpas.addAll(buildFP1_9_21(fp1))
      fpas.addAll(buildFP2_9_16(fp2))

      and: "a mocked out dao, returning the actual flow patterns."
      def flowPatternActualDAO = Mock(FlowPatternActualDAO) {
         findAllForPropertyAndDateRange(property, plannerModel.getDates()) >> fpas
      }

      and: "a new loader"
      def loader = new ActualFlowPatternLoader();
      loader.flowPatternActualDAO = flowPatternActualDAO

      when: "the loader is asked to load"
      loader.load(plannerModel)

      then: "the actual flow patterns exist"
      plannerModel.actualFlowPatterns != null

      and: "it returns the correct flow pattern when asked by ID and date"
      def flowPatternOpt1 = plannerModel.actualFlowPatterns.getActualFlowPatternForDate(1001, LocalDate.of(2015, 9, 14))
      def flowPatternOpt2 = plannerModel.actualFlowPatterns.getActualFlowPatternForDate(1001, LocalDate.of(2015, 9, 21))
      def flowPatternOpt3 = plannerModel.actualFlowPatterns.getActualFlowPatternForDate(1002, LocalDate.of(2015, 9, 16))
      flowPatternOpt1.isPresent()
      flowPatternOpt2.isPresent()
      flowPatternOpt3.isPresent()
      validate1001_9_14(flowPatternOpt1)
      validate1001_9_21(flowPatternOpt2)
      validate1002_9_16(flowPatternOpt3)

      and: "requesting an flow pattern for a date that does not have data returns an empty optional"
      !plannerModel.actualFlowPatterns.getActualFlowPatternForDate(1001, LocalDate.of(2015, 9, 16)).isPresent()
      !plannerModel.actualFlowPatterns.getActualFlowPatternForDate(1002, LocalDate.of(2015, 9, 14)).isPresent()
   }

   def buildFP1_9_14(flowPattern) {
      List<FlowPatternActual> flowPatternActuals = buildFPBase(flowPattern, LocalDate.of(2015, 9, 14))
      flowPatternActuals[20].setActualValue(20)
      flowPatternActuals[21].setActualValue(30)
      flowPatternActuals[22].setActualValue(35)
      flowPatternActuals[50].setActualValue(40)
      flowPatternActuals[51].setActualValue(25)
      return flowPatternActuals
   }

   def buildFP1_9_21(flowPattern) {
      List<FlowPatternActual> flowPatternActuals = buildFPBase(flowPattern, LocalDate.of(2015, 9, 21))
      flowPatternActuals[24].setActualValue(30)
      flowPatternActuals[25].setActualValue(40)
      flowPatternActuals[40].setActualValue(55)
      flowPatternActuals[41].setActualValue(60)
      flowPatternActuals[42].setActualValue(25)
      return flowPatternActuals
   }

   def buildFP2_9_16(flowPattern) {
      List<FlowPatternActual> flowPatternActuals = buildFPBase(flowPattern, LocalDate.of(2015, 9, 16))
      flowPatternActuals[70].setActualValue(50)
      flowPatternActuals[71].setActualValue(65)
      flowPatternActuals[72].setActualValue(75)
      flowPatternActuals[73].setActualValue(30)
      flowPatternActuals[74].setActualValue(55)
      return flowPatternActuals
   }

   def buildFPBase(flowPattern, date) {
      def flowPatternActualsForDate = []
      (1..96).each{i ->
         flowPatternActualsForDate.add(new FlowPatternActual(flowPattern: flowPattern, statDate: date, periodNo: i))
      }
      return flowPatternActualsForDate;
   }

   void validate1001_9_14(flowPatternOpt) {
      with(flowPatternOpt.get()) {
         it.property == property
         name == "test"
         totalPercent == 100.00
         totalUnits == 150
         flowPatternPeriod.size() == 96
         (0..19).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
         with(flowPatternPeriod[20]) {
            periodNo == 21
            actualValue == 20
            Numbers.round(patternValue, 5) == 13.33333
         }
         with(flowPatternPeriod[21]) {
            periodNo == 22
            actualValue == 30
            Numbers.round(patternValue, 5) == 20.0
         }
         with(flowPatternPeriod[22]) {
            periodNo == 23
            actualValue == 35
            TDouble.round(patternValue, 5) == 23.33333
         }
         (23..49).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
         with(flowPatternPeriod[50]) {
            periodNo == 51
            actualValue == 40
            TDouble.round(patternValue, 5) == 26.66667
         }
         with(flowPatternPeriod[51]) {
            periodNo == 52
            actualValue == 25
            TDouble.round(patternValue, 5) == 16.66667
         }
         (52..95).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
      }
   }

   void validate1001_9_21(flowPatternOpt) {
      with(flowPatternOpt.get()) {
         it.property == property
         name == "test"
         totalPercent == 100.00
         totalUnits == 210
         flowPatternPeriod.size() == 96
         (0..23).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
         with(flowPatternPeriod[24]) {
            periodNo == 25
            actualValue == 30
            TDouble.round(patternValue, 5) == 14.28571
         }
         with(flowPatternPeriod[25]) {
            periodNo == 26
            actualValue == 40
            TDouble.round(patternValue, 5) == 19.04762
         }
         (26..39).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
         with(flowPatternPeriod[40]) {
            periodNo == 41
            actualValue == 55
            TDouble.round(patternValue, 5) == 26.19048
         }
         with(flowPatternPeriod[41]) {
            periodNo == 42
            actualValue == 60
            TDouble.round(patternValue, 5) == 28.57143
         }
         with(flowPatternPeriod[42]) {
            periodNo == 43
            actualValue == 25
            TDouble.round(patternValue, 5) == 11.90476
         }
         (43..95).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
      }
   }

   void validate1002_9_16(flowPatternOpt) {
      with(flowPatternOpt.get()) {
         it.property == property
         name == "test1"
         totalPercent == 100.00
         totalUnits == 275
         flowPatternPeriod.size() == 96
         (0..69).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
         with(flowPatternPeriod[70]) {
            periodNo == 71
            actualValue == 50
            TDouble.round(patternValue, 5) == 18.18182
         }
         with(flowPatternPeriod[71]) {
            periodNo == 72
            actualValue == 65
            TDouble.round(patternValue, 5) == 23.63636
         }
         with(flowPatternPeriod[72]) {
            periodNo == 73
            actualValue == 75
            TDouble.round(patternValue, 5) == 27.27273
         }
         with(flowPatternPeriod[73]) {
            periodNo == 74
            actualValue == 30
            TDouble.round(patternValue, 5) == 10.90909
         }
         with(flowPatternPeriod[74]) {
            periodNo == 75
            actualValue == 55
            TDouble.round(patternValue, 5) == 20.0
         }
         (75..95).each { index ->
            assertZeros(flowPatternPeriod[index], index)
         }
      }
   }

   def assertZeros(fpp, index) {
      assert fpp.periodNo == index + 1
      assert fpp.actualValue == null
      assert fpp.patternValue == 0
   }
}
