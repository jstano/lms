package com.stano.planner.engine.workcontent.calculator

import com.stano.planner.engine.audit.WorkContentLogger
import com.stano.planner.engine.entities.AssignmentPlannerSettings
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.ShiftRelatedStandardValue
import com.stano.planner.engine.entities.WorkContentLogDetail
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.KbiRelatedResults
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardValueFilter
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardsFilter
import java.time.LocalDate
import java.time.LocalTime
import spock.lang.Specification

class TotalWorkMinutesForStandardsCalculatorTest extends Specification {

   ShiftRelatedStandardsFilter shiftRelatedStandardsFilter = Mock(ShiftRelatedStandardsFilter)
   AssignmentShiftDetailService assignmentShiftDetailService = Mock(AssignmentShiftDetailService)
   ShiftRelatedStandardValueFilter shiftRelatedStandardValueFilter = Mock(ShiftRelatedStandardValueFilter)
   CalculateWorkMinutesPerUnit calculateWorkMinutesPerUnit = Mock(CalculateWorkMinutesPerUnit)

   TotalWorkMinutesForStandardsCalculator totalWorkMinutesForStandardsCalculator = new TotalWorkMinutesForStandardsCalculator(
      assignmentShiftDetailService: assignmentShiftDetailService,
      shiftRelatedStandardsFilter: shiftRelatedStandardsFilter,
      shiftRelatedStandardValueFilter: shiftRelatedStandardValueFilter,
      calculateWorkMinutesPerUnit: calculateWorkMinutesPerUnit
   )

   LocalDate shiftDate = LocalDate.of()
   PlannerSettings plannerSettings = new AssignmentPlannerSettings(maxShift: 8)
   PlannerModel plannerModel = Mock(PlannerModel) {
      getStandardSet() >> Mock(StandardSet)
   }
   AssignmentShiftDetail assignmentShiftDetail = new AssignmentShiftDetail(startTime: LocalTime.of(0, 0, 0), endTime: LocalTime.of(8, 0, 0))
   GeneratorParameters generatorParameters = new GeneratorParameters(plannerModel, Mock(Assignment), plannerSettings, shiftDate, assignmentShiftDetail)

   def "test totalWorkMinutes"() {
      KBI kbi1 = Mock(KBI)
      KBI kbi2 = Mock(KBI)

      ShiftRelatedStandardValue shiftRelatedStandardValue = Mock(ShiftRelatedStandardValue)
      shiftRelatedStandardValue.getValue() >> standardValue

      def shiftRelatedStandard1 = new ShiftRelatedStandard(id: 1, kbi: kbi1, units: Units.HOURS)
      def shiftRelatedStandard2 = new ShiftRelatedStandard(id: 2, kbi: kbi2, units: Units.HOURS)
      def kbiValue1 = 10
      def kbiValue2 = 20

      def flowedResults = Mock(KbiRelatedResults)
      def workContentLogger = Mock(WorkContentLogger)

      plannerModel.getKbiRelatedResults() >> flowedResults
      flowedResults.getWorkContentLogger() >> workContentLogger
      def workContentLogDetail1 = Mock(WorkContentLogDetail)
      def workContentLogDetail2 = Mock(WorkContentLogDetail)
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard1) >> workContentLogDetail1
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard2) >> workContentLogDetail2

      plannerModel.getKbiValue(shiftRelatedStandard1.getKbi(), shiftDate) >> kbiValue1
      plannerModel.getKbiValue(shiftRelatedStandard2.getKbi(), shiftDate) >> kbiValue2

      assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, shiftRelatedStandard1.getKbi(), plannerModel, generatorParameters.getAssignmentShift()) >> assignmentShiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, shiftRelatedStandard2.getKbi(), plannerModel, generatorParameters.getAssignmentShift()) >> secondAssignmentShiftDetail
      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue1, plannerModel, shiftDate, shiftRelatedStandard1) >> shiftRelatedStandardValue
      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue2, plannerModel, shiftDate, shiftRelatedStandard2) >> shiftRelatedStandardValue

      shiftRelatedStandardsFilter.filterStandardsForNonStaff(generatorParameters) >> [shiftRelatedStandard1, shiftRelatedStandard2]

      calculateWorkMinutesPerUnit.calculate(shiftRelatedStandard1.getUnits(),
                                            shiftRelatedStandardValue.getValue(),
                                            kbiValue1,
                                            generatorParameters.getPlannerSettings().getMaxShift(), workContentLogDetail1) >> totalWork1
      calculateWorkMinutesPerUnit.calculate(shiftRelatedStandard2.getUnits(),
                                            shiftRelatedStandardValue.getValue(),
                                            kbiValue2,
                                            generatorParameters.getPlannerSettings().getMaxShift(), workContentLogDetail2) >> totalWork2

      when:
      def total = totalWorkMinutesForStandardsCalculator.totalWorkMinutes(generatorParameters)

      then:
      expectedValue == total

      where:
      expectedValue | totalWork1 | totalWork2 | workType          | standardValue | assignmentShiftDetail       | secondAssignmentShiftDetail
      6000          | 6000       | 5000       | WorkType.VARIABLE | 10            | Mock(AssignmentShiftDetail) | null
      11000         | 6000       | 5000       | WorkType.VARIABLE | 10            | Mock(AssignmentShiftDetail) | Mock(AssignmentShiftDetail)
      0             | 1000       | 5000       | WorkType.DAILY    | null          | null                        | null
   }

   def "calculation uses suppress value"() {
      ShiftRelatedStandard shiftRelatedStandard = new ShiftRelatedStandard(suppressValue: suppressValue, kbi: Mock(KBI))
      ShiftRelatedStandardValue shiftRelatedStandardValue = new ShiftRelatedStandardValue()
      WorkContentLogDetail workContentLogDetail = new WorkContentLogDetail()
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard) >> workContentLogDetail
      plannerModel.getKbiValue(shiftRelatedStandard.getKbi(), shiftDate) >> kbiValue
      shiftRelatedStandardsFilter.filterStandardsForNonStaff(generatorParameters) >> [shiftRelatedStandard]
      assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate,
                                                            shiftRelatedStandard.getKbi(),
                                                            plannerModel,
                                                            generatorParameters.getAssignmentShift()) >> Mock(AssignmentShiftDetail)
      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue,
                                                                   plannerModel,
                                                                   shiftDate,
                                                                   shiftRelatedStandard) >> shiftRelatedStandardValue

      when:
      totalWorkMinutesForStandardsCalculator.totalWorkMinutes(generatorParameters)

      then:
      workContentLogDetail.suppressValue == suppressValue
      1 * calculateWorkMinutesPerUnit.calculate(*_) >> {args ->
         assert args.size() == 5
         assert args[2] == suppressedValue
         return 0
      }

      where:
      kbiValue | suppressValue | suppressedValue
      100      | 101           | 0
      100      | 100           | 0
      101      | 100           | 1
      100      | 0             | 100
   }
}
