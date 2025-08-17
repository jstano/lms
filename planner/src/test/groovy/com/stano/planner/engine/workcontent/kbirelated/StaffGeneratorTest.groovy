package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.audit.WorkContentLogger
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.DistributionMethod
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.NonFlowedDistributionMethod
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.ShiftRelatedRange
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.ShiftRelatedStandardValue
import com.stano.planner.engine.entities.Units
import com.stano.planner.engine.entities.WorkContentLogDetail
import com.stano.planner.engine.entities.WorkType
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.calculator.CalculateWorkMinutesPerUnit
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorFactory
import com.stano.planner.engine.workcontent.kbirelated.distributors.FlowPlanDistributor
import com.stano.planner.engine.workcontent.kbirelated.distributors.NonFlowedWorkDistributor
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardValueFilter
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardsFilter
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Ignore
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

class StaffGeneratorTest extends Specification {

   ShiftRelatedStandardsFilter shiftRelatedStandardsFilter = Mock(ShiftRelatedStandardsFilter)
   ShiftRelatedStandardValueFilter shiftRelatedStandardValueFilter = Mock(ShiftRelatedStandardValueFilter)
   CalculateWorkMinutesPerUnit calculateWorkMinutesPerUnit = Mock(CalculateWorkMinutesPerUnit)
   NonFlowedWorkDistributor distributor = Mock(NonFlowedWorkDistributor) {
      distribute(_, _, _) >> []
   }
   DistributorFactory distributorFactory = Mock(DistributorFactory) {
      getNonFlowedDistributor(_) >> distributor
   }


   StaffGenerator staffGenerator = new StaffGenerator()

   def "calculation uses suppress value"() {
      staffGenerator.shiftRelatedStandardsFilter = shiftRelatedStandardsFilter
      staffGenerator.shiftRelatedStandardValueFilter = shiftRelatedStandardValueFilter
      staffGenerator.calculateWorkMinutesPerUnit = calculateWorkMinutesPerUnit
      staffGenerator.distributorFactory = distributorFactory

      ShiftRelatedStandard shiftRelatedStandard = new ShiftRelatedStandard(suppressValue: suppressValue, kbi: Mock(KBI), units: Units.HOURS, nonFlowedDistributionMethod: NonFlowedDistributionMethod.BEGINNING)
      ShiftRelatedRange shiftRelatedStandardRange = new ShiftRelatedRange(fromVolume: 1, toVolume: 100)
      ShiftRelatedStandardValue shiftRelatedStandardValue = new ShiftRelatedStandardValue(value: 801.0, shiftRelatedRange: shiftRelatedStandardRange)

      GeneratorParameters generatorParameters = Mock(GeneratorParameters) {
         getPlannerModel() >> Mock(PlannerModel) {
            getKbiValue(_, _) >> kbiValue
         }
         getPlannerSettings() >> Mock(PlannerSettings) {
            getMaxShift() >> 1
         }
         getAssignmentShiftDetail() >> Mock(AssignmentShiftDetail) {
            getShiftLength() >> 1
         }
      }
      WorkContentLogDetail workContentLogDetail = new WorkContentLogDetail()
      KbiRelatedResults kbiRelatedResults = Mock(KbiRelatedResults) {
         getWorkContentLogger() >> Mock(WorkContentLogger) {
            createNewWorkContentLogDetail(shiftRelatedStandard) >> workContentLogDetail
         }
      }

      shiftRelatedStandardsFilter.filterStandardsForStaff(generatorParameters) >> [shiftRelatedStandard]
      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(_, _, _, _) >> shiftRelatedStandardValue

      when:
      staffGenerator.handleStaffWork(generatorParameters, 0, kbiRelatedResults)

      then:
      workContentLogDetail.kbiValue == kbiValue
      workContentLogDetail.suppressValue == suppressValue
      1 * calculateWorkMinutesPerUnit.calculate(*_) >> {args ->
         assert args.size() == 5
         assert args[2] == suppresedValue
         return 0
      }

      where:
      kbiValue | suppressValue | suppresedValue
      100      | 101           | 0
      100      | 100           | 0
      101      | 100           | 1
   }

   @Ignore
   void testHandleStaffWork() {

      def date = LocalDate.of(2013, 1, 1)
      def startDateTime = date.toLocalDateTime(LocalTime.of(8, 0))
      def endDateTime = date.toLocalDateTime(LocalTime.of(16, 0))
      def dateTimeRange = DateTimeRange.of(startDateTime, endDateTime)
      def periodLength = 30
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(dateTimeRange, periodLength)
      def plannerModel = Mock(PlannerModel)
      def plannerSettings = Mock(PlannerSettings)
      def generatorParameters = Mock(GeneratorParameters)
      AssignmentShiftDetail assignmentShiftDetail = Mock(AssignmentShiftDetail)
      def kbi1 = Mock(KBI)
      def kbi2 = Mock(KBI)
      def kbi3 = Mock(KBI)
      def standardValue1 = 801.0
      def standardValue2 = 802.0
      def standardValue3 = 803.0
      def numberOfShifts = 10
      def shiftRelatedStandardRange1 = new ShiftRelatedRange(fromVolume: 1, toVolume: 100)
      def shiftRelatedStandardRange2 = new ShiftRelatedRange(fromVolume: 2, toVolume: 200)
      def shiftRelatedStandardRange3 = new ShiftRelatedRange(fromVolume: 3, toVolume: 300)

      def shiftRelatedStandard1 = new ShiftRelatedStandard(workType: WorkType.STAFF, kbi: kbi1, units: Units.HOURS, distributionMethod: DistributionMethod.FLOWED)
      def shiftRelatedStandard2 = new ShiftRelatedStandard(workType: WorkType.STAFF, kbi: kbi2, units: Units.HOURS, distributionMethod: DistributionMethod.FLOWED)
      def shiftRelatedStandard3 = new ShiftRelatedStandard(workType: WorkType.DAILY, kbi: kbi3, units: Units.HOURS, distributionMethod: DistributionMethod.FLOWED)
      def shiftRelatedStandardValue1 = new ShiftRelatedStandardValue(value: standardValue1, shiftRelatedRange: shiftRelatedStandardRange1)
      def shiftRelatedStandardValue2 = new ShiftRelatedStandardValue(value: standardValue2, shiftRelatedRange: shiftRelatedStandardRange2)
      def shiftRelatedStandardValue3 = new ShiftRelatedStandardValue(value: standardValue3, shiftRelatedRange: shiftRelatedStandardRange3)

      def kbiValue1 = 501
      def kbiValue2 = 502
      def kbiValue3 = 503
      def maxShift = 8.0
      def workTotal1 = 901
      def workTotal2 = 902
      def workTotal3 = 903
      def flowedResults = Mock(KbiRelatedResults)
      def workContentLogger = Mock(WorkContentLogger)
      flowedResults.getWorkContentLogger() >> workContentLogger
      def workContentLogDetail1 = new WorkContentLogDetail()
      def workContentLogDetail2 = new WorkContentLogDetail()
      def workContentLogDetail3 = new WorkContentLogDetail()

      workContentLogger.createNewWorkContentLogDetail(shiftRelatedStandard1) >> workContentLogDetail1
      workContentLogger.createNewWorkContentLogDetail(shiftRelatedStandard2) >> workContentLogDetail2
      workContentLogger.createNewWorkContentLogDetail(shiftRelatedStandard3) >> workContentLogDetail3

      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength
      generatorParameters.getShiftDate() >> date
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

      assignmentShiftDetail.getShiftLength() >> 8.0

      plannerModel.getKbiValue(kbi1, date) >> kbiValue1
      plannerModel.getKbiValue(kbi2, date) >> kbiValue2
      plannerModel.getKbiValue(kbi3, date) >> kbiValue3

      def shiftRelatedStandardsFilter = Mock(ShiftRelatedStandardsFilter)
      def shiftRelatedStandardValueFilter = Mock(ShiftRelatedStandardValueFilter)
      def calculateWorkMinutesPerUnit = Mock(CalculateWorkMinutesPerUnit)
      def distributorFactory = Mock(DistributorFactory)
      def flowPlanDistributor = Mock(FlowPlanDistributor)

      def staffGenerator = new StaffGenerator()
      staffGenerator.shiftRelatedStandardsFilter = shiftRelatedStandardsFilter
      staffGenerator.shiftRelatedStandardValueFilter = shiftRelatedStandardValueFilter
      staffGenerator.calculateWorkMinutesPerUnit = calculateWorkMinutesPerUnit
      staffGenerator.distributorFactory = distributorFactory

      plannerSettings.getMaxShift() >> maxShift

      shiftRelatedStandardsFilter.filterStandardsForStaff(generatorParameters) >> [shiftRelatedStandard1, shiftRelatedStandard2, shiftRelatedStandard3]

      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue1, plannerModel, date, shiftRelatedStandard1) >> shiftRelatedStandardValue1
      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue2, plannerModel, date, shiftRelatedStandard2) >> shiftRelatedStandardValue2
      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue3, plannerModel, date, shiftRelatedStandard3) >> shiftRelatedStandardValue3

      calculateWorkMinutesPerUnit.calculate(Units.HOURS, standardValue1, kbiValue1, maxShift, workContentLogDetail1) >> workTotal1
      calculateWorkMinutesPerUnit.calculate(Units.HOURS, standardValue2, kbiValue2, maxShift, workContentLogDetail2) >> workTotal2
      calculateWorkMinutesPerUnit.calculate(Units.HOURS, standardValue3, kbiValue3, maxShift, workContentLogDetail3) >> workTotal3

      def distributionItem1 = Mock(DistributionItem)
      def distributionItem2 = Mock(DistributionItem)
      def distributedResults1 = [distributionItem1]
      def distributedResults2 = [distributionItem2]
      def distributedResults3 = []

      distributorFactory.getDistributor(_) >> flowPlanDistributor
      flowPlanDistributor.distribute(workTotal1 * numberOfShifts, shiftRelatedStandard1, generatorParameters) >> distributedResults1

      flowPlanDistributor.distribute(workTotal2 * numberOfShifts, shiftRelatedStandard2, generatorParameters) >> distributedResults2

      flowPlanDistributor.distribute(workTotal3 * numberOfShifts, shiftRelatedStandard3, generatorParameters) >> distributedResults3

      when:
      def results = staffGenerator.handleStaffWork(generatorParameters, numberOfShifts, flowedResults)

      then:
      results.size() == 2
      results[0] == distributedResults1
      results[1] == distributedResults2
      workContentLogDetail1.kbiValue == 501
      workContentLogDetail1.fromVolume == 1
      workContentLogDetail1.toVolume == 100
      workContentLogDetail1.standardValue == 801

      workContentLogDetail2.kbiValue == 502
      workContentLogDetail2.fromVolume == 2
      workContentLogDetail2.toVolume == 200
      workContentLogDetail2.standardValue == 802
   }
}
