package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.SpreadStandard
import com.stano.planner.engine.entities.SpreadStandardRange
import com.stano.planner.engine.entities.SpreadStandardValue
import com.stano.planner.engine.entities.WorkContentLogDetail
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.FlowPlanSpreadDistributor
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.engine.workcontent.utlities.SpreadStandardDetailFilter
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

public class FixedSpreadStandardsProcessorTest extends Specification {

   def SpreadStandardDetailFilter spreadStandardValuesFilter = Mock()
   def AssignmentShiftDetailService assignmentShiftDetailService = Mock()
   def GeneratorParameters generatorParameters = Mock()
   def PlannerModel plannerModel = Mock()
   def LocalDate shiftDate = LocalDate.of(2013, 10, 04)
   def workContentLogDetail = new WorkContentLogDetail()
   def spreadStandardsProcessor = new FixedSpreadStandardsProcessor()

   def "test processSpreadStandards"() {
      def startTime = LocalTime.of(8, 0)
      def endTime = LocalTime.of(16, 0)

      def flowPlanSpreadDistributor = Mock(FlowPlanSpreadDistributor)

      spreadStandardsProcessor.spreadStandardDetailFilter = spreadStandardValuesFilter
      spreadStandardsProcessor.flowPlanSpreadDistributor = flowPlanSpreadDistributor

      def kbi = Mock(KBI)
      def spreadStandard = new SpreadStandard(kbi: kbi)

      def kbiValue = 100
      plannerModel.getKbiValue(spreadStandard.getKbi(), shiftDate) >> kbiValue
      plannerModel.getCurrentWorkLogDetail() >> workContentLogDetail

      def spreadStandardRange = new SpreadStandardRange(fromVolume: 1, toVolume: 100)

      def spreadStandardValue = new SpreadStandardValue(spreadStandardRange: spreadStandardRange)

      spreadStandardValuesFilter.getSpreadStandardDetail(kbiValue, plannerModel, shiftDate, spreadStandard) >> spreadStandardValue
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(shiftDate.toLocalDateTime(startTime), shiftDate.toLocalDateTime(endTime), 0)

      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getPlannerModel() >> plannerModel
      def assignmentShift = Mock(AssignmentShift)
      generatorParameters.getAssignmentShift() >> assignmentShift
      generatorParameters.getShiftDate() >> dateTimeRangeWithPeriodLength

      def detail = Mock(AssignmentShiftDetail)

      detail.getStartTime() >> startTime
      detail.getEndTime() >> endTime
      assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, kbi, plannerModel, assignmentShift) >> detail

      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      def spreadArray = [1, 2]
      flowPlanSpreadDistributor.spreadIt(spreadStandardValue, dateTimeRangeWithPeriodLength) >> spreadArray

      when:
      def results = spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard)

      then:
      results == spreadArray
      workContentLogDetail.kbiValue == 100
      workContentLogDetail.fromVolume == 1
      workContentLogDetail.toVolume == 100

   }

   def testNullSpreadStandardValue() {
      def kbi = Mock(KBI)
      def kbiValue = 100

      def spreadStandard = new SpreadStandard(kbi: kbi)
      spreadStandardsProcessor.spreadStandardDetailFilter = spreadStandardValuesFilter
      spreadStandardValuesFilter.getSpreadStandardDetail(kbiValue, plannerModel, shiftDate, spreadStandard) >> null

      when:
      def results = spreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard)

      then:
      results == null
   }
}
