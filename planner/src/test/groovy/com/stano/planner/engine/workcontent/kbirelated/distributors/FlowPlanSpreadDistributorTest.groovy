package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.engine.entities.SpreadStandardValue
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.SpreadValuesToDistributionConverter
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class FlowPlanSpreadDistributorTest extends Specification {

   def "testing the method"() {

      def flowPlanSpreadDistributor = new FlowPlanSpreadDistributor()
      def SpreadValuesToDistributionConverter spreadValuesToDistributionConverter = Mock()
      def SpreadStandardValue spreadStandardValue = Mock()
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(LocalDateTime.of(), LocalDateTime.of(), 30)
      flowPlanSpreadDistributor.spreadValuesToDistributionConverter = spreadValuesToDistributionConverter

      when:
      flowPlanSpreadDistributor.spreadIt(spreadStandardValue, dateTimeRangeWithPeriodLength)

      then:
      1 * spreadValuesToDistributionConverter.convertSpreadValuesToDistributionItemList(spreadStandardValue, dateTimeRangeWithPeriodLength)


   }
}
