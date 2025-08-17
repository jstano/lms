package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.ShiftRelatedRange
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.ShiftRelatedStandardValue
import com.stano.planner.engine.entities.TaskStandardDetail
import com.stano.planner.engine.entities.Units
import com.stano.planner.engine.entities.WorkContentLogDetail
import com.stano.planner.engine.entities.WorkType
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import com.stano.planner.engine.workcontent.calculator.CalculateWorkMinutesPerUnit
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardTaskDetailFilter
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardValueFilter
import spock.lang.Shared
import spock.lang.Specification

import java.time.LocalDate

class WorkTotalMinutesCalculatorTest extends Specification {

   def GeneratorParameters generatorParameters = Mock()

   def Assignment job = Mock()
   AssignmentShiftDetail assignmentShiftDetail = Mock(AssignmentShiftDetail) {
      getShiftLength() >> 8
   }
   def PlannerModel plannerModel = Mock(PlannerModel)
   def PlannerSettings plannerSettings = Mock() {
      getMaxShift() >> 8
   }
   def ShiftRelatedStandardValueFilter shiftRelatedStandardValueFilter = Mock()
   def ShiftRelatedStandardTaskDetailFilter shiftRelatedStandardTaskDetailFilter = Mock()
   def CalculateWorkMinutesPerUnit calculateWorkMinutesPerUnit = Mock()

   @Shared taskStandardDetail = Mock(TaskStandardDetail)
   @Shared workTotalMinutesCalculator = new WorkTotalMinutesCalculator();

   def setup() {
      workTotalMinutesCalculator.shiftRelatedStandardValueFilter = shiftRelatedStandardValueFilter
      workTotalMinutesCalculator.shiftRelatedStandardTaskDetailFilter = shiftRelatedStandardTaskDetailFilter
      workTotalMinutesCalculator.calculateWorkMinutesPerUnit = calculateWorkMinutesPerUnit
      generatorParameters.getPlannerSettings() >> plannerSettings
      generatorParameters.getAssignmentShiftDetail() >> assignmentShiftDetail

   }

   def "testing calculateMinutes to see that the correct method is called"() {
      def kbiValue = 1
      def kbi = Mock(KBI)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      shiftRelatedStandard.getUnits() >> Units.HOURS_PER_UNIT
      shiftRelatedStandard.getWorkType() >> workType
      shiftRelatedStandard.getKbi() >> kbi
      def workContentLogDetail = Mock(WorkContentLogDetail)
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard) >> workContentLogDetail

      def environmentData = Mock(EnvironmentData)
      plannerModel.getEnvironmentData() >> environmentData
      def environment = Mock(Environment)
      environmentData.getEnvironmentForKBIAndDate(kbi, shiftDate) >> environment


      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue, plannerModel, shiftDate, shiftRelatedStandard) >> ssrv
      shiftRelatedStandardTaskDetailFilter.getTaskStandardDetail(kbiValue, plannerModel, shiftDate, shiftRelatedStandard) >> detail
      calculateWorkMinutesPerUnit.calculateFrequencyMinutes(detail, workContentLogDetail, kbiValue, environment) >> expectedResult
      calculateWorkMinutesPerUnit.calculate(shiftRelatedStandard.getUnits(), 1, kbiValue, generatorParameters.getPlannerSettings().getMaxShift(), workContentLogDetail) >> expectedResult

      expect:
      expectedResult == workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard, 1, shiftDate, generatorParameters, plannerModel)

      where:
      expectedResult | workType          | detail             | ssrv
      600            | WorkType.VARIABLE | null               | new ShiftRelatedStandardValue(value: 1, shiftRelatedRange: new ShiftRelatedRange(fromVolume: 1, toVolume: 100))
      0              | WorkType.VARIABLE | null               | null
      600            | WorkType.TASK     | taskStandardDetail | null
      0              | WorkType.TASK     | null               | null
      0              | WorkType.DAILY    | null               | null
   }

   def "calculation uses suppress value"() {
      ShiftRelatedStandard shiftRelatedStandard = new ShiftRelatedStandard(suppressValue: suppressValue)
      WorkContentLogDetail workContentLogDetail = new WorkContentLogDetail()
      plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard) >> workContentLogDetail
      LocalDate shiftDate = LocalDate.of(2013, 1, 1)
      shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(_, _, _, _) >> new ShiftRelatedStandardValue(shiftRelatedRange: new ShiftRelatedRange())

      when:
      workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard, kbiValue, shiftDate, generatorParameters, plannerModel)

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
}
