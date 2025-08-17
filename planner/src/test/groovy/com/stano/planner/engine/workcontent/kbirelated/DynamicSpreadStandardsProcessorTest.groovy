package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.DynamicSpreadStandard
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.InheritedPlannerSettings
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.PeriodLength
import com.stano.planner.engine.entities.SpreadStandard
import com.stano.planner.engine.entities.SpreadStandardRange
import com.stano.planner.engine.entities.SpreadStandardType
import com.stano.planner.engine.entities.Units
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.stano.planner.engine.workcontent.utlities.DynamicSpreadProvider
import com.stano.planner.engine.workcontent.utlities.DynamicSpreadService
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.engine.workcontent.utlities.SpreadStandardDetailFilter
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.DayOfWeek

class DynamicSpreadStandardsProcessorTest extends Specification {

   KBI kbi = new KBI(id: 101)
   def shiftDate = ld(2016, 2, 1)
   SpreadStandard spreadStandard = new SpreadStandard(kbi: kbi, spreadStandardType: SpreadStandardType.DYNAMIC)
   PlannerModel plannerModel = new PlannerModel(environmentData: new EnvironmentData())
   def environment_Mon = new Environment(dayOfWeek: DayOfWeek.MON)
   def environments = new Environments([environment_Mon], [])
   GeneratorParameters generatorParameters = new GeneratorParameters(plannerModel,
                                                                     new Assignment(),
                                                                     new InheritedPlannerSettings(periodLength: PeriodLength.FIFTEEN.minutesPerPeriod),
                                                                     shiftDate,
                                                                     new AssignmentShiftDetail(startTime: lt(1, 0), endTime: lt(3, 0)))
   def processor = new DynamicSpreadStandardsProcessor()

   def "if no DynamicSpreadValues for the KBI and Shift date then nothing to generate" () {

      given: "the planner model contains a mocked Dynamic spread provider that is setup"
      DynamicSpreadProvider dynamicSpreadProvider = new DynamicSpreadProvider([(kbi.id): [:]])
      plannerModel.dynamicSpreadProvider = dynamicSpreadProvider

      when: "the processor is asked to process"
      def results = processor.processSpreadStandards(plannerModel, generatorParameters, spreadStandard)

      then: "null is returned"
      results == null
   }

   def "if dynamic spread values exist, then convert them into work based on the spread standard configuration"() {

      given: "a spread standard is configured with multiple ranges"
      spreadStandard.dynamicSpreadUnitType = Units.UNITS_PER_PERSON
      def spreadStandardRange1 = new SpreadStandardRange(spreadStandard: spreadStandard, fromVolume: 1, toVolume: 100)
      def spreadStandardRange2 = new SpreadStandardRange(spreadStandard: spreadStandard, fromVolume: 101, toVolume: 200)
      def spreadStandardRange3 = new SpreadStandardRange(spreadStandard: spreadStandard, fromVolume: 400, toVolume: Integer.MAX_VALUE)
      spreadStandard.spreadStandardRanges = [spreadStandardRange1, spreadStandardRange2, spreadStandardRange3]
      def dynamicSpreadStandard1_Mon = new DynamicSpreadStandard(environment: environment_Mon, spreadStandardRange: spreadStandardRange1, value: 20)
      def dynamicSpreadStandard2_Mon = new DynamicSpreadStandard(environment: environment_Mon, spreadStandardRange: spreadStandardRange2, value: 30)
      def dynamicSpreadStandard3_Mon = new DynamicSpreadStandard(environment: environment_Mon, spreadStandardRange: spreadStandardRange3, value: 50)
      spreadStandardRange1.dynamicSpreadStandards = [dynamicSpreadStandard1_Mon]
      spreadStandardRange2.dynamicSpreadStandards = [dynamicSpreadStandard2_Mon]
      spreadStandardRange3.dynamicSpreadStandards = [dynamicSpreadStandard3_Mon]

      and: "the planner model has a Dynamic spread provider that has the dynamic spread provider mocked out to simplify the test setup"
      DynamicSpreadProvider dynamicSpreadProvider = Mock(DynamicSpreadProvider)
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(dtr(ldt(shiftDate, 1, 0), ldt(shiftDate, 3, 0)), PeriodLength.FIFTEEN.minutesPerPeriod)
      dynamicSpreadProvider.getService(kbi, dateTimeRangeWithPeriodLength) >> new DynamicSpreadService(kbi,
                                                                                                       dateTimeRangeWithPeriodLength, [40, 161, 350, 428, 0, 0, 0, 0])
      plannerModel.dynamicSpreadProvider = dynamicSpreadProvider

      plannerModel.environments = environments

      processor.distributionItemListCreator = new DistributionItemListCreator()
      processor.spreadStandardDetailFilter = new SpreadStandardDetailFilter()

      when: "processor is asked to process"
      def results = processor.processSpreadStandards(plannerModel, generatorParameters, spreadStandard)

      then: "the correct results is returned"
      results.size() == 192

      results[0..3].each { DistributionItem di ->
         assert di.valuePerPeriod == 0
      }
      results[4].valuePerPeriod == 30.0
      results[5].valuePerPeriod == 80.5
      results[6].valuePerPeriod == 0.0
      results[7].valuePerPeriod == 128.4
      results[8..191].each { DistributionItem di ->
         assert di.valuePerPeriod == 0
      }

   }
}
