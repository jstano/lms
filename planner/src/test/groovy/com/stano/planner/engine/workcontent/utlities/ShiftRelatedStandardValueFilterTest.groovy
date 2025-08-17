package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.ShiftRelatedRange
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.ShiftRelatedStandardValue
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import spock.lang.Shared
import spock.lang.Specification

import java.time.LocalDate

public class ShiftRelatedStandardValueFilterTest extends Specification {

   @Shared shiftRelatedStandardValue = new ShiftRelatedStandardValue()

   def testFilter() {
      def shiftRelatedStandardValueFilter = new ShiftRelatedStandardValueFilter()
      def kbi = Mock(KBI)
      def date = LocalDate.of(2013, 1, 1)

      def environments = new Environments([new Environment(dayOfWeek: DayOfWeek.TUE)], [])

      def environmentData = Mock(EnvironmentData)
      environmentData.getEnvironmentForKBIAndDate(kbi, date) >> environment1

      def plannerModel = Mock(PlannerModel)
      plannerModel.getEnvironmentData() >> environmentData
      plannerModel.getEnvironments() >> environments

      def shiftRelatedRange = new ShiftRelatedRange(fromVolume: fromVolume, toVolume: toVolume,
                                                    shiftRelatedStandardValues: [shiftRelatedStandardValue])
      def shiftRelatedStandard = new ShiftRelatedStandard(kbi: kbi, shiftRelatedRanges: [shiftRelatedRange])

      shiftRelatedStandardValue.value = value
      shiftRelatedStandardValue.id = 0
      shiftRelatedStandardValue.shiftRelatedRange = null
      shiftRelatedStandardValue.environment = environment1

      expect:
      expectedResult == shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue, plannerModel, date, shiftRelatedStandard)


      where:
      expectedResult            | kbiValue | fromVolume | toVolume | environment1           | environment2           | value
      null                      | 1        | 2          | 100      | null                   | null                   | 100
      shiftRelatedStandardValue | 1        | 1          | 200      | new Environment(ID: 1) | new Environment(ID: 2) | 200
      shiftRelatedStandardValue | 1        | 1          | 300      | new Environment(ID: 1) | new Environment(ID: 1) | 250
   }


}
