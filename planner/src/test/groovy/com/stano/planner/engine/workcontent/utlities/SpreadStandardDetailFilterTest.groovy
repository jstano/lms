package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.SpreadStandard
import com.stano.planner.engine.entities.SpreadStandardRange
import com.stano.planner.engine.entities.SpreadStandardValue
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import java.time.LocalDate
import spock.lang.Shared
import spock.lang.Specification

public class SpreadStandardDetailFilterTest extends Specification {

   @Shared spreadStandardValue = new SpreadStandardValue()

   def testFilter() {

      def kbi = Mock(KBI)

      spreadStandardValue.spreadValues = [0,0,0,0,0,0]
      spreadStandardValue.id = 0
      spreadStandardValue.environment = environment1

      def spreadStandardRange = new SpreadStandardRange()
      spreadStandardRange.toVolume = toVolume
      spreadStandardRange.fromVolume = fromVolume
      spreadStandardRange.spreadStandardValues = [spreadStandardValue]

      def spreadStandard = new SpreadStandard(kbi: kbi, spreadStandardType: SpreadStandardType.FIXED, spreadStandardRanges: [spreadStandardRange])
      spreadStandardRange.spreadStandard = spreadStandard

      def spreadStandardValuesFilter = new SpreadStandardDetailFilter()

      def environments = new Environments([new Environment(dayOfWeek: DayOfWeek.TUE)], [])

      def environmentData = Mock(EnvironmentData)
      environmentData.getEnvironmentForKBIAndDate(kbi, date) >> environment1

      def plannerModel = Mock(PlannerModel)
      plannerModel.getEnvironmentData() >> environmentData
      plannerModel.getEnvironments() >> environments

      expect:
      expectedResult == spreadStandardValuesFilter.getSpreadStandardDetail(kbiValue, plannerModel, date, spreadStandard)

      where:
      expectedResult       | kbiValue | fromVolume | toVolume | date            | environment1           | environment2           | value
      null                 | 1        | 2          | 100      | ldt(2013, 1, 1) | null                   | null                   | 100
      spreadStandardValue | 1        | 1          | 100      | ldt(2013, 1, 1) | new Environment(ID: 1) | new Environment(ID: 2) | 200
      spreadStandardValue | 1        | 1          | 100      | ldt(2013, 1, 1) | new Environment(ID: 1) | new Environment(ID: 1) | 250

   }

   def ldt(int year, int month, int day) {
      LocalDate.of(year, month, day)
   }
}
