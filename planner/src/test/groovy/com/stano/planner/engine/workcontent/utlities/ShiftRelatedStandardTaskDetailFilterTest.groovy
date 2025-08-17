package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.ShiftRelatedRange
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.TaskStandardDetail
import com.stano.planner.engine.entities.TaskStandardRange
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import spock.lang.Shared
import spock.lang.Specification

import java.time.LocalDate

public class ShiftRelatedStandardTaskDetailFilterTest extends Specification {

   @Shared taskStandardDetail = new TaskStandardDetail(taskStandardRanges: [new TaskStandardRange()])
   @Shared dow = DayOfWeek.TUE

   def testFilter() {


      def shiftRelatedStandardTaskDetailFilter = new ShiftRelatedStandardTaskDetailFilter()
      def kbi = Mock(KBI)
      def date = LocalDate.of(2013, 1, 1)

      def environments = new Environments([environment1], [])
      environments.getEnvironmentForDate(date) >> environment1

      def environmentData = Mock(EnvironmentData)
      environmentData.getEnvironmentForKBIAndDate(kbi, date) >> environment1

      def plannerModel = Mock(PlannerModel)
      plannerModel.getEnvironmentData() >> environmentData
      plannerModel.getEnvironments() >> environments

      taskStandardDetail.setName("test detail")
      taskStandardDetail.setDescription("test procedure")
      taskStandardDetail.setNumberOfItems(1)
      taskStandardDetail.setReasonableExpectancy(5.0)


      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi, taskStandardDetails: [taskStandardDetail])
      def shiftRelatedRange = new ShiftRelatedRange(fromVolume: fromVolume, toVolume: toVolume)
      shiftRelatedStandard.addShiftRelatedRange(shiftRelatedRange)

      def taskStandardFrequency = TestShiftRelatedStandardCreator.createTaskStandardFrequency(1, environment2)
      taskStandardDetail.getTaskStandardRanges().get(0).addTaskStandardFrequency(taskStandardFrequency)


      expect:
      expectedResult == shiftRelatedStandardTaskDetailFilter.getTaskStandardDetail(kbiValue, plannerModel, date, shiftRelatedStandard)


      where:
      expectedResult     | kbiValue | fromVolume | toVolume | environment1                            | environment2
      null               | 241      | 1          | 240      | new Environment(ID: 10, dayOfWeek: dow) | new Environment(ID: 20, dayOfWeek: dow)
      null               | 1        | 1          | 240      | new Environment(ID: 1, dayOfWeek: dow)  | new Environment(ID: 2, dayOfWeek: dow)
      null               | 250      | 241        | 384      | new Environment(ID: 1, dayOfWeek: dow)  | new Environment(ID: 2, dayOfWeek: dow)
//      taskStandardDetail | 250      | 241        | 384      | new Environment(ID: 2, dayOfWeek: dow)  | new Environment(ID: 2, dayOfWeek: dow)
//      taskStandardDetail | 399      | 385        | 528      | new Environment(ID: 1, dayOfWeek: dow)  | new Environment(ID: 1, dayOfWeek: dow)
   }


}
