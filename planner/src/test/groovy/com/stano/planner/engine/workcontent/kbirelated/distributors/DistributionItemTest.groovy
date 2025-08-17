package com.stano.planner.engine.workcontent.kbirelated.distributors

import com.stano.planner.util.TimeValuePair
import spock.lang.Specification

import java.time.LocalDateTime
import java.time.LocalTime

public class DistributionItemTest extends Specification {

   def distributionItem = new DistributionItem(12, LocalDateTime.of(2013, 07, 23, 12, 30), 30);

   def "bean test "() {

      expect:
      distributionItem.valuePerPeriod == 30
      distributionItem.period == 12
      distributionItem.dateTime == LocalDateTime.of(2013, 07, 23, 12, 30)
      distributionItem.toTimeValuePair() == new TimeValuePair(LocalTime.of(12, 30), 30.0)
   }

   def "test setValuePerPeriod method"() {
      distributionItem.valuePerPeriod = 100

      expect:
      distributionItem.valuePerPeriod == 100
   }

   def "test increment method"() {
      distributionItem.addToPeriodValue(30)

      expect:
      distributionItem.valuePerPeriod == 60
   }

   def "test decrement method"() {
      distributionItem.subtractFromPeriodValue(30)

      expect:
      distributionItem.valuePerPeriod == 0
   }
}
