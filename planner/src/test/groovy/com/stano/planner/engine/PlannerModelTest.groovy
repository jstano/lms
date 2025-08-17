package com.stano.planner.engine

import com.stano.planner.engine.audit.WorkContentLogger
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.workcontent.kbirelated.KbiRelatedResults
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import com.stano.planner.engine.entities.DistributionMethod
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.PlannedShiftWeightingCalculatorType
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.Units
import com.stano.planner.engine.entities.WorkType
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.FlowPlan
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.KBILaborConfig
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.PlannedShiftWeightingCalculator
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.InheritedPlannerSettings
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.SpreadStandard
import com.stano.planner.engine.entities.WorkContentLogArray
import com.stano.planner.engine.entities.WorkContentLogArrayType
import com.stano.planner.engine.entities.WorkContentLogDetail
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import spock.lang.Specification

import static com.stano.planner.engine.entities.StandardType.KBI_RELATED

class PlannerModelTest extends Specification {
   def shiftDate = LocalDate.now()
   def assignment = Mock(Assignment)
   def job = Mock(Assignment)
   def plannerSettings = Mock(PlannerSettings)
   def assignmentShift = Mock(AssignmentShift)
   def kbi = Mock(KBI)
   def workType = WorkType.STAFF
   def units = Units.HOURS
   def distributionMethod = DistributionMethod.FLOWED
   def earliestWorkTime = LocalTime.of(9, 30)
   def latestWorkTime = LocalTime.of(17, 45)
   static def testDate = LocalDate.now()
   static def kbi1 = new KBI(id:101)
   static def kbi2 = new KBI(id:102)
   static def flowPattern1 = new FlowPattern()
   static def flowPattern2 = new FlowPattern()
   static def flowPattern3 = new FlowPattern()
   static def flowPattern4 = new FlowPattern()
   static FlowPlan flowPlan = new FlowPlan()
   static KBILaborConfig kbiLaborConfig = new KBILaborConfig()

   def setup() {
      kbi.setID(101)
   }

   def "test LaborStructure"() {
      def laborStructure = new LaborStructure(new ArrayList<Assignment>(),
                                              new HashMap<Integer, Map<Integer, PlannerSettings>>(),
                                              new HashMap<Assignment, Map<StandardSet, ShiftRelatedStandard>>(),
                                              new HashMap<Assignment, Map<StandardSet, AssignmentShift>>());
      def plannerModel = new PlannerModel()
      plannerModel.laborStructure = laborStructure

      expect:
      plannerModel.getLaborStructure() == laborStructure
   }

   def testDates() {
      def dates = ArbitraryDateRange.of(LocalDate.of(2013, 1, 1), LocalDate.of(2013, 12, 31));

      PlannerModel PlannerModel = new PlannerModel(dates: dates);

      expect:
      PlannerModel.dates == dates

   }

   def testStandardSetId() {
      def standardSet = new StandardSet(id: 1)

      PlannerModel plannerModel = new PlannerModel(standardSet: standardSet);

      expect:
      plannerModel.getStandardSet().getID() == 1;

   }

   def testClearSchedules() {

      def clearSchedules = true
      PlannerModel plannerModel = new PlannerModel(clearSchedules: clearSchedules);

      expect:
      plannerModel.isClearSchedules() == true
   }

   def testReCalculate() {

      def recalculate = true
      PlannerModel plannerModel = new PlannerModel(calculateKBIs: recalculate);

      expect:
      plannerModel.isCalculateKBIs() == true
   }


   def testValidPlanType() {

      def plannerModel = new PlannerModel()
      plannerModel.plannerMode = plannerMode

      expect:
      result == plannerModel.getPrimaryPlanType()

      where:
      plannerMode           | result
      PlannerMode.PROJECTED | PlanType.FORECAST
      PlannerMode.STANDARD  | PlanType.STANDARD
   }

   def testValidPlanTypes() {

      def plannerModel = new PlannerModel()
      plannerModel.plannerMode = plannerMode

      expect:
      plannerModel.getPlanTypes() == result

      where:
      plannerMode           | result
      PlannerMode.PROJECTED | [PlanType.FORECAST, PlanType.ORIGINAL]
      PlannerMode.STANDARD  | [PlanType.STANDARD]
   }

   def testLoggingFlag() {
      def plannerModel = new PlannerModel()


      when:
      plannerModel.setLogCalculations(condition)

      then:
      result == plannerModel.isLogCalculations()

      where:
      condition | result
      true      | true
      false     | false
   }

   def testEventLaborFlag() {
      def plannerModel = new PlannerModel()

      when:
      plannerModel.launchedFromEventLabor = isLaunchedFromEventLabor

      then:
      plannerModel.launchedFromEventLabor == expectedResult

      where:
      isLaunchedFromEventLabor | expectedResult
      false      | false
      true       | true
   }

   def testFlowedResultsNotNull() {

      when:
      def plannerModel = new PlannerModel()

      then:
      assert plannerModel.kbiRelatedResults != null
      assert plannerModel.getKbiRelatedResults().getWorkContentLogger() != null
      assert plannerModel.getKbiRelatedResults().getWorkContents() != null
      assert plannerModel.getKbiRelatedResults().getPlannedShifts() != null
   }

   def testAddingWorkContentLog() {

      PlannerModel plannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED, logCalculations: true)
      def generatorParameters = buildGeneratorParameters()

      generatorParameters.getPlannerModel() >> plannerModel

      def workContentLogger = Mock(WorkContentLogger)
      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      plannerModel.createNewWorkContentLog(generatorParameters)

      when:
      def workContentLog = plannerModel.getCurrentWorkContentLog()

      then:
      workContentLog != null
      workContentLog.planType == PlanType.ORIGINAL
      workContentLog.assignment == assignment
      workContentLog.job == assignment
      workContentLog.assignmentShift == assignmentShift
      workContentLog.maxShift == 8.0
      workContentLog.minShift == 4.0
   }


   def testAddingNewWorkContentLogDetailAndRetrievingIt() {
      PlannerModel plannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED, logCalculations: true)
      plannerModel.setLogCalculations(true)
      def generatorParameters = buildGeneratorParameters()
      generatorParameters.getPlannerModel() >> plannerModel
      def workContentLogger = Mock(WorkContentLogger)
      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      def shiftRelatedStandard = buildShiftRelatedStandard()
      plannerModel.createNewWorkContentLog(generatorParameters)

      when:
      def workContentLogDetail = plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard)

      then:
      workContentLogDetail.kbi.getID() == kbi.getID()
      workContentLogDetail.workType == workType
      workContentLogDetail.units == units
      workContentLogDetail.distributionMethod == distributionMethod
      workContentLogDetail.earliestWorkStartTime == earliestWorkTime
      workContentLogDetail.latestWorkEndTime == latestWorkTime
      workContentLogDetail.ignoreRetention == true
   }

   def testAddingNewWorkContentLogDetailForSpreadStandard() {

      def workContentLogger = Mock(WorkContentLogger)

      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      def workContentLogDetail = Mock(WorkContentLogDetail)

      def spreadStandard = new SpreadStandard()
      workContentLogger.createNewWorkContentLogDetail(spreadStandard) >> workContentLogDetail

      PlannerModel plannerModel = new PlannerModel(kbiRelatedResults: flowedResults)

      expect:
      plannerModel.createNewWorkContentLogDetail(spreadStandard) == workContentLogDetail
   }


   def testCurrentWorkLogDetailRetrieval() {
      PlannerModel plannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED, logCalculations: true)

      def generatorParameters = buildGeneratorParameters()
      generatorParameters.getPlannerModel() >> plannerModel
      def workContentLogger = Mock(WorkContentLogger)
      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      def shiftRelatedStandard = buildShiftRelatedStandard()
      plannerModel.createNewWorkContentLog(generatorParameters)
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard)

      when:
      def workContentLogDetail = plannerModel.getCurrentWorkLogDetail()

      then:
      workContentLogDetail.kbi.getID() == kbi.getID()
      workContentLogDetail.workType == workType
      workContentLogDetail.units == units
      workContentLogDetail.distributionMethod == distributionMethod
      workContentLogDetail.earliestWorkStartTime == earliestWorkTime
      workContentLogDetail.latestWorkEndTime == latestWorkTime
      workContentLogDetail.ignoreRetention == true
   }

   def testCurrentWorkLogDetailRetrievalWhenLoggingIsOff() {
      PlannerModel plannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED, logCalculations: false)

      def generatorParameters = buildGeneratorParameters()
      generatorParameters.getPlannerModel() >> plannerModel
      def workContentLogger = Mock(WorkContentLogger)
      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      def shiftRelatedStandard = buildShiftRelatedStandard()
      plannerModel.createNewWorkContentLog(generatorParameters)
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard)

      when:
      def workContentLogDetail = plannerModel.getCurrentWorkLogDetail()

      then:
      workContentLogDetail.kbi == kbi
      workContentLogDetail.workType == workType
      workContentLogDetail.units == units
      workContentLogDetail.distributionMethod == distributionMethod
      workContentLogDetail.earliestWorkStartTime == earliestWorkTime
      workContentLogDetail.latestWorkEndTime == latestWorkTime
   }


   def testAddingDistributionItemToCurrentWorkLogDetail() {
      PlannerModel plannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED, logCalculations: isLogging)
      def distributionItemListCreator = new DistributionItemListCreator();
      def dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 12, 4, 8, 0), LocalDateTime.of(2013, 12, 4, 16, 00))

      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 10)
      def distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      def workContentLogDetailArrayType = WorkContentLogDetailArrayType.MINUTES

      def generatorParameters = buildGeneratorParameters()
      generatorParameters.getPlannerModel() >> plannerModel
      def workContentLogger = Mock(WorkContentLogger)
      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      def shiftRelatedStandard = buildShiftRelatedStandard()
      plannerModel.createNewWorkContentLog(generatorParameters)
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard)

      def workContentLogDetail = plannerModel.getCurrentWorkLogDetail()

      assert workContentLogDetail.getWorkContentLogDetailArrays().size() == 0

      when:
      plannerModel.addDistributionListToCurrentWorkLogDetail(distributionArray, workContentLogDetailArrayType)

      then:
      def workContentLogDetail1 = plannerModel.getCurrentWorkLogDetail()
      workContentLogDetail1.getWorkContentLogDetailArrays().size() == resultSize

      where:
      resultSize | isLogging
      1          | true
      0          | false
   }


   def testAddingWorkContentLogArrayToCurrentWorkContentLog() {
      PlannerModel plannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED, logCalculations: true)
      def generatorParameters = buildGeneratorParameters()
      generatorParameters.getPlannerModel() >> plannerModel

      def workContentLogger = Mock(WorkContentLogger)
      def flowedResults = Mock(KbiRelatedResults)
      flowedResults.getWorkContentLogger() >> workContentLogger

      plannerModel.createNewWorkContentLog(generatorParameters)
      def workContentLog = plannerModel.getCurrentWorkContentLog()

      assert workContentLog != null
      assert workContentLog.getWorkContentLogArrays() != null
      assert workContentLog.getWorkContentLogArrays().size() == 0

      def distributionItemListCreator = new DistributionItemListCreator();
      def dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 12, 4, 8, 0), LocalDateTime.of(2013, 12, 4, 16, 00))
      def dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 10)
      def distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      def arrayType = WorkContentLogArrayType.BODIES_MAX
      def workContentLogArray = new WorkContentLogArray()
      workContentLogArray.setWorkContentLogArrayType(arrayType)
      workContentLogArray.setValues(distributionItemListCreator.convert(distributionArray))


      when:
      plannerModel.addWorkContentLogArrayToCurrentWorkLog(workContentLogArray)

      then:
      def workContentLog1 = plannerModel.getCurrentWorkContentLog()
      workContentLog1.getWorkContentLogArrays() != null
      workContentLog1.getWorkContentLogArrays().size() == 1
      workContentLog1.getWorkContentLogArrays().get(0).workContentLogArrayType == arrayType

   }

   def testScheduledPlannedShifts() {

      def job1 = new Assignment(ID: 101)
      def job2 = new Assignment(ID: 102)
      def job3 = new Assignment(ID: 103)

      def job1Shifts = [Mock(PlannedShift), Mock(PlannedShift)]
      def job2Shifts = [Mock(PlannedShift), Mock(PlannedShift), Mock(PlannedShift)]

      def plannerModel = new PlannerModel()

      plannerModel.scheduledPlannedShifts = [101: job1Shifts,
                                            102: job2Shifts]

      expect:
      plannerModel.getScheduledPlannedShiftsForJob(job1) == job1Shifts
      plannerModel.getScheduledPlannedShiftsForJob(job2) == job2Shifts
      plannerModel.getScheduledPlannedShiftsForJob(job3).isEmpty()
   }

   def testExistingPlannedShifts() {

      def job1 = new Assignment(ID: 101)
      def job2 = new Assignment(ID: 102)
      def job3 = new Assignment(ID: 103)

      def job1Shifts = [Mock(PlannedShift), Mock(PlannedShift)]
      def job2Shifts = [Mock(PlannedShift), Mock(PlannedShift), Mock(PlannedShift)]

      def plannerModel = new PlannerModel()

      plannerModel.existingForecastEventLaborPlannedShifts = [101: job1Shifts,
                                             102: job2Shifts]

      expect:
      plannerModel.getExistingPlannedShiftsForJob(job1, PlanType.FORECAST) == job1Shifts
      plannerModel.getExistingPlannedShiftsForJob(job2, PlanType.FORECAST) == job2Shifts
      plannerModel.getExistingPlannedShiftsForJob(job3, PlanType.FORECAST).isEmpty()
   }


   def "test weighting calculators get loaded and retrieved correctly"() {
      def plannerModel = new PlannerModel()

      def availableCalculators = PlannedShiftWeightingCalculatorType.values().inject([]) {List list, entry ->
         list.add(new PlannedShiftWeightingCalculator(calculatorType: entry))
         list
      }

      when:
      plannerModel.setAvailableWeightingCalculators(availableCalculators)

      then:
      def shiftCalculators = plannerModel.getAvailableShiftAllocatorWeightingCalculators()
      shiftCalculators.size() == 3
      shiftCalculators.calculatorType as Set == [PlannedShiftWeightingCalculatorType.PREFERRED_START,
         PlannedShiftWeightingCalculatorType.SHIFT_WEIGHTING,
         PlannedShiftWeightingCalculatorType.SHIFT_OVERLAP] as Set

      and:
      def workContentCalculators = plannerModel.getAvailableWorkContentWeightingCalculators()
      workContentCalculators.size() == 4
      workContentCalculators.calculatorType as Set == [PlannedShiftWeightingCalculatorType.ROOM_PRIORITY,
         PlannedShiftWeightingCalculatorType.CONSTRAINED_WORK,
         PlannedShiftWeightingCalculatorType.TASK_PRIORITY,
         PlannedShiftWeightingCalculatorType.WORK_DURATION] as Set
   }

   def "returns correct value when asked if this is an event labor" () {
      given: "a planner model"
      def standardSet = new StandardSet(id :1)
      def plannerModel = new PlannerModel(standardSet: standardSet)

      and: "a labor structure with some event labor and non-event labor jobs in it"
      def job1 = new Assignment(id: 1)
      def job2 = new Assignment(id: 2)
      def plannerSettings1 = new InheritedPlannerSettings(standardType: KBI_RELATED)
      def plannerSettings2 = new InheritedPlannerSettings(standardType: KBI_RELATED)
      plannerModel.laborStructure = new LaborStructure([job1, job2],
                                                       [(job1.id) : [(standardSet.getId()) : plannerSettings1], (job2.id) : [(standardSet.getId()) : plannerSettings2]],
                                                       [] as Map,
                                                       [] as Map)

      when:
      plannerModel.currentAssignment = job1

      then:
      !plannerModel.isCurrentAssignmentAnEventLaborJob()

      when:
      plannerModel.currentAssignment = job2

      then:
      plannerModel.isCurrentAssignmentAnEventLaborJob()



   }

   def GeneratorParameters buildGeneratorParameters() {
      def generatorParameters = Mock(GeneratorParameters)

      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getAssignment() >> assignment
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getPlannerSettings() >> plannerSettings
      plannerSettings.getMaxShift() >> 8.0
      plannerSettings.getMinShift() >> 4.0


      return generatorParameters
   }

   def ShiftRelatedStandard buildShiftRelatedStandard() {
      def shiftRelatedStandard = new ShiftRelatedStandard()
      shiftRelatedStandard.setKbi(kbi)
      shiftRelatedStandard.setWorkType(workType)
      shiftRelatedStandard.setUnits(units)
      shiftRelatedStandard.setDistributionMethod(distributionMethod)
      shiftRelatedStandard.setEarliestWorkStartTime(earliestWorkTime)
      shiftRelatedStandard.setLatestWorkEndTime(latestWorkTime)
      shiftRelatedStandard.setIgnoreRetention(true)

      return shiftRelatedStandard
   }

   def "should return the correct list of all KBI ids loaded " () {
      def plannerModel = new PlannerModel()
      plannerModel.setKbiMap([(new KBI(id:101)) : [null : null], (new KBI(id: 102)) : [null : null]])

      when:
      def results = plannerModel.getKBIIds()

      then:
      results.size() == 2
      results.containsAll([101, 102])
   }

   def "should return the correct FlowPattern for the requested KBI and Date" () {


      def testDateRange = ArbitraryDateRange.of(testDate.minusDays(1), testDate.plusDays(4))
      def plannerModel = new PlannerModel()
      plannerModel.setDates(testDateRange)
      plannerModel.setKbiMap([(kbi1): [null: null], (kbi2): [null: null]])

      plannerModel.setTempFlowPatternsByKBIId([(kbi1.getId()):
                                                  [(testDate): flowPattern1,
                                                   (testDate.plusDays(1)): flowPattern2],
                                               (kbi2.getId()):
                                                  [(testDate.plusDays(1)): flowPattern3,
                                                   (testDate.plusDays(2)): flowPattern1,
                                                   (testDate.plusDays(3)): flowPattern4]])

      expect:
      expectedResult == plannerModel.getTempFlowPatternForKBIAndDate(inputKBI, inputDate)


      where:
      inputKBI | inputDate             | expectedResult
      kbi1     | testDate.minusDays(1) | Optional.empty()
      kbi1     | testDate              | Optional.of(flowPattern1)
      kbi1     | testDate.plusDays(1)  | Optional.of(flowPattern2)
      kbi1     | testDate.plusDays(2)  | Optional.empty()
      kbi2     | testDate              | Optional.empty()
      kbi2     | testDate.plusDays(1)  | Optional.of(flowPattern3)
      kbi2     | testDate.plusDays(2)  | Optional.of(flowPattern1)
      kbi2     | testDate.plusDays(3)  | Optional.of(flowPattern4)
      kbi2     | testDate.plusDays(4)  | Optional.empty()

   }

   def 'returns the correct flow plan for the given kbi'() {
      PlannerModel plannerModel = new PlannerModel()
      plannerModel.setKBIToEnvFlowPlanMap([1: [2: flowPlan]])

      expect:
      plannerModel.getEnvFlowPlanForKBIAndEnvironment(kbiId, environmentId) == expectedResult

      where:
      kbiId  | environmentId | expectedResult
      1      | 2             | Optional.of(flowPlan)
      2      | 2             | Optional.empty()
      2      | 1             | Optional.empty()
      3      | 3             | Optional.empty()
   }

   def 'returns the correct labor config for the given kbi'() {
      PlannerModel plannerModel = new PlannerModel()
      plannerModel.setKBIToKBILaborConfigMap([1: kbiLaborConfig])

      expect:
      plannerModel.getKBILaborConfigForKBI(kbiId) == expectedResult

      where:
      kbiId  | expectedResult
      1      |  Optional.of(kbiLaborConfig)
      2      |  Optional.empty()
   }
}
