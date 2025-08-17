package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders

import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

class VaryingWorkSpreaderTest extends Specification {

   def startDateTime = LocalDateTime.of(2016, 8, 21, 8, 0)
   def endDateTime = LocalDateTime.of(2016, 8, 21, 16, 0)
   def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, 15)
   def workArray = new ArrayList<DistributionItem>(96);

   def plannerSettings = Mock(PlannerSettings)
   def generatorParameters = Mock(GeneratorParameters)

   def varyingWorkSpreader = new VaryingWorkSpreader()

   def setup() {

      plannerSettings.getLimitShiftToMaxShift() >> false
      generatorParameters.getPlannerSettings() >> plannerSettings

      LocalDateTime periodDateTime = LocalDateTime.of(2016, 8, 21, 0, 0)
      for (int period = 0; period < 96; period++) {
         workArray.add(new DistributionItem(period, periodDateTime, 0.0))
         periodDateTime = periodDateTime.plusMinutes(15)
      }
   }

   def "distributing 12 minutes of work should put 12 minutes in the first period"() {

      when:
      varyingWorkSpreader.populateArrayWithWorkMinutes(12, generatorParameters, dateTimeRangeWithPeriodLength, workArray)

      then:
      workArray[0..31].each { assert it.valuePerPeriod == 0.0 }
      workArray[32].valuePerPeriod == 12
      workArray[33..95].each { assert it.valuePerPeriod == 0.0 }
   }

   def "distributing 480 minutes of work should put 15 minutes in every period between 8:00 and 16:00 exclusive"() {

      when:
      varyingWorkSpreader.populateArrayWithWorkMinutes(480, generatorParameters, dateTimeRangeWithPeriodLength, workArray)

      then:
      workArray[0..31].each { assert it.valuePerPeriod == 0.0 }
      workArray[32..63].each { assert it.valuePerPeriod == 15.0 }
      workArray[64..95].each { assert it.valuePerPeriod == 0.0 }
   }

   def "distributing 510 minutes of work should put 15 minutes in every period between 8:00 and 16:00 exclusive and put an extra 15 minutes at 15:30 and 15:00"() {

      when:
      varyingWorkSpreader.populateArrayWithWorkMinutes(510, generatorParameters, dateTimeRangeWithPeriodLength, workArray)

      then:
      workArray[0..31].each { assert it.valuePerPeriod == 0.0 }
      workArray[32..61].each { assert it.valuePerPeriod == 15.0 }
      workArray[62].valuePerPeriod == 30.0
      workArray[63].valuePerPeriod == 30.0
      workArray[64..95].each { assert it.valuePerPeriod == 0.0 }
   }

   def "distributing 990 minutes of work should put 30 minutes in every period between 8:00 and 16:00 exclusive and put an extra 15 minutes at 08:00"() {

      when:
      varyingWorkSpreader.populateArrayWithWorkMinutes(990, generatorParameters, dateTimeRangeWithPeriodLength, workArray)

      then:
      workArray[0..31].each { assert it.valuePerPeriod == 0.0 }
      workArray[32].valuePerPeriod == 45.0
      workArray[33].valuePerPeriod == 45.0
      workArray[34..63].each { assert it.valuePerPeriod == 30.0 }
      workArray[64..95].each { assert it.valuePerPeriod == 0.0 }
   }

//   def "distributing 1755 minutes of work should put 60 minutes in every period between 14:00 and 22:00 exclusive and put an extra 30 minutes at 08:00"() {
//
//      when:
//      varyingWorkSpreader.populateArrayWithWorkMinutes(1755, generatorParameters, dateTimeRangeWithPeriodLength, workArray)
//
//      then:
//      workArray[0..31].each { assert it.valuePerPeriod == 0.0 }
//      workArray[16].valuePerPeriod == 90.0
//      workArray[17..31].each { assert it.valuePerPeriod == 60.0 }
//      workArray[64..95].each { assert it.valuePerPeriod == 0.0 }
//   }

   def "distributing 480 minutes of work with limitShiftToMaxShift enabled with a max shift of 4 hours should put 60 minutes in every period between 8:00 and 12:00 exclusive"() {

      def startDateTime = LocalDateTime.of(2016, 8, 21, 8, 0)
      def endDateTime = LocalDateTime.of(2016, 8, 21, 16, 0)
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, 30)

      def plannerSettings = Mock(PlannerSettings)
      def generatorParameters = Mock(GeneratorParameters)

      generatorParameters.getMaxShiftLengthInPeriods() >> 8
      generatorParameters.getPlannerSettings() >> plannerSettings
      plannerSettings.getLimitShiftToMaxShift() >> true

      when:
      varyingWorkSpreader.populateArrayWithWorkMinutes(480, generatorParameters, dateTimeRangeWithPeriodLength, workArray)

      then:
      workArray[0..15].each { assert it.valuePerPeriod == 0.0 }
      workArray[16].valuePerPeriod == 60.0
      workArray[17].valuePerPeriod == 60.0
      workArray[18].valuePerPeriod == 60.0
      workArray[19].valuePerPeriod == 60.0
      workArray[20].valuePerPeriod == 60.0
      workArray[21].valuePerPeriod == 60.0
      workArray[22].valuePerPeriod == 60.0
      workArray[23].valuePerPeriod == 60.0
      workArray[24..47].each { assert it.valuePerPeriod == 0.0 }
   }

   def "distributing 480 minutes of work with limitShiftToMaxShift enabled with a max shift of 4 hours should put 60 minutes in every period between 8:00 and 12:00 exclusive #2"() {

      def startDateTime = LocalDateTime.of(2016, 8, 21, 8, 0)
      def endDateTime = LocalDateTime.of(2016, 8, 21, 16, 0)
      def dateTimeRangeWithPeriodLength = DateTimeRangeWithPeriodLength.of(startDateTime, endDateTime, 30)

      def plannerSettings = Mock(PlannerSettings)
      def generatorParameters = Mock(GeneratorParameters)

      generatorParameters.getMaxShiftLengthInPeriods() >> 16
      generatorParameters.getPlannerSettings() >> plannerSettings
      plannerSettings.getLimitShiftToMaxShift() >> true

      when:
      varyingWorkSpreader.populateArrayWithWorkMinutes(510, generatorParameters, dateTimeRangeWithPeriodLength, workArray)

      then:
      workArray[0..15].each { assert it.valuePerPeriod == 0.0 }
      workArray[16..30].each { assert it.valuePerPeriod == 30.0 }
      workArray[31].valuePerPeriod == 60.0
      workArray[32..47].each { assert it.valuePerPeriod == 0.0 }
   }
}
