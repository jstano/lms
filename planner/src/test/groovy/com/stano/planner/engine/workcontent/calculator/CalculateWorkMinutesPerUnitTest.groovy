package com.stano.planner.engine.workcontent.calculator

import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.TaskStandardDetail
import com.stano.planner.engine.entities.TaskStandardFrequency
import com.stano.planner.engine.entities.TaskStandardRange
import com.stano.planner.engine.entities.WorkContentLogDetail
import spock.lang.Specification

public class CalculateWorkMinutesPerUnitTest extends Specification {


   def calculateWorkMinutesPerUnit = new CalculateWorkMinutesPerUnit()


   public void setupSpec() {
      TestUtils.initResourceManager();
   }

   def testCalculations() {

      def workContentLogDetail = Mock(WorkContentLogDetail)

      expect:
      calculateWorkMinutesPerUnit.calculate(units, standardValue, kbiValue, shiftLength, workContentLogDetail) == result

      where:
      result | units                  | standardValue | kbiValue | shiftLength
      0.0    | Units.HOURS_PER_UNIT   | 0.0           | 1        | 1
      0.0    | Units.HOURS            | 0.0           | 1        | 1
      0.0    | Units.MINUTES          | 0.0           | 1        | 1
      0.0    | Units.MINUTES_PER_UNIT | 0.0           | 1        | 1
      0.0    | Units.UNITS_PER_HOUR   | 0.0           | 1        | 1
      0.0    | Units.UNITS_PER_MINUTE | 0.0           | 1        | 1
      0.0    | Units.UNITS_PER_PERSON | 0.0           | 1        | 1
      0.0    | Units.UNITS_PER_SHIFT  | 0.0           | 1        | 1
      60.0   | Units.HOURS_PER_UNIT   | 1.0           | 1        | 1
      120.0  | Units.HOURS_PER_UNIT   | 2.0           | 1        | 1
      240.0  | Units.HOURS_PER_UNIT   | 2.0           | 2        | 10
      1.0    | Units.UNITS_PER_MINUTE | 1.0           | 1        | 1
      0.5    | Units.UNITS_PER_MINUTE | 2.0           | 1        | 1
      120.0  | Units.HOURS            | 2.0           | 1        | 1
      30.0   | Units.UNITS_PER_SHIFT  | 2.0           | 1        | 1
      300.0  | Units.UNITS_PER_SHIFT  | 2.0           | 1        | 10
      2.0    | Units.MINUTES          | 2.0           | 1        | 1
      2.0    | Units.MINUTES_PER_UNIT | 2.0           | 1        | 1
      2.0    | Units.MINUTES_PER_UNIT | 2.0           | 1        | 10
      60.0   | Units.UNITS_PER_HOUR   | 2.0           | 2        | 1
      300.0  | Units.UNITS_PER_HOUR   | 2.0           | 10       | 1
   }


   def testCalculateFrequencyMinutes() {

      def environment1 = new Environment(ID: 1)
      def environment2 = new Environment(ID: 2)
      def taskStandardFrequency1 = new TaskStandardFrequency(environment: environment1, frequency: 10)
      def taskStandardFrequency2 = new TaskStandardFrequency(environment: environment2, frequency: 20)

      def taskStandardRange1 = new TaskStandardRange(fromVolume: 1, toVolume: 100, taskStandardFrequencies: [taskStandardFrequency1, taskStandardFrequency2])

      def taskStandardRange2 = new TaskStandardRange(fromVolume: 101, toVolume: 200)
      def taskStandardDetail = new TaskStandardDetail(taskStandardRanges: [taskStandardRange1, taskStandardRange2], numberOfItems: 10, reasonableExpectancy: 1.589235)

      def workContentLogDetail = new WorkContentLogDetail()
      def kbiValue = 10


      def calculateWorkMinutesPerUnit = new CalculateWorkMinutesPerUnit()


      when:
      def results = calculateWorkMinutesPerUnit.calculateFrequencyMinutes(taskStandardDetail, workContentLogDetail, kbiValue, environment1)

      then:
      results == 158.9235
      workContentLogDetail.workInMinutes == 158.9235
      workContentLogDetail.formula == "15.89 * 10"

   }


}
