package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.BeginningWorkSpreader
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class NonFlowedWorkDistributorTest extends Specification {

   def "testing the method"() {

      def workInMinutes = 100
      def beginningSpreader = Mock(BeginningWorkSpreader)
      def shiftRelatedStandard = Mock(ShiftRelatedStandard)
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(LocalDateTime.of(), LocalDateTime.of(), 30)

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> dateTimeRangeWithPeriodLength
      generatorParameters.getShiftDateRange() >> dateTimeRangeWithPeriodLength

      def resultArray1 = []
      def distributionItemListCreator = Mock(DistributionItemListCreator)

      def beginningDistributor = new NonFlowedWorkDistributor(beginningSpreader)
      beginningDistributor.distributionItemListCreator = distributionItemListCreator

      when:
      def resultArray = beginningDistributor.distribute(workInMinutes, shiftRelatedStandard, generatorParameters)

      then:
      1 * distributionItemListCreator.createArray(generatorParameters) >> resultArray1

      then:
      1 * beginningSpreader.populateArrayWithWorkMinutes(workInMinutes, generatorParameters, dateTimeRangeWithPeriodLength, resultArray1);

      then:
      resultArray == resultArray1
   }
}
