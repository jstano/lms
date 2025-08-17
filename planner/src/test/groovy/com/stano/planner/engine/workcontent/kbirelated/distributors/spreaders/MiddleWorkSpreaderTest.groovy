package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders

import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorTestValidation
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedCalculationResult
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDateTime

public class MiddleWorkSpreaderTest extends Specification {

   def middleWorkDistributor
   def shiftRecordBean
   def detail
   def plannerModel
   def generatorParameters
   def plannerSettings
   def distributorTestValidation
   def dateTimeRange24
   def dateTimeRange48
   def dateTimeRangeWithPeriodLength
   def distributionArray
   def distributionItemListCreator = new DistributionItemListCreator();

   def setup() {
      dateTimeRange24 = new DateTimeRange(LocalDateTime.of(2013, 7, 24, 8, 0), LocalDateTime.of(2013, 7, 24, 16, 00))
      dateTimeRange48 = new DateTimeRange(LocalDateTime.of(2013, 7, 24, 23, 0), LocalDateTime.of(2013, 7, 25, 7, 00))

      middleWorkDistributor = new MiddleWorkSpreader();
      shiftRecordBean = Mock(SimpleNonFlowedCalculationResult)
      detail = Mock(AssignmentShiftDetail)
      plannerModel = Mock(PlannerModel)
      generatorParameters = Mock(GeneratorParameters)
      plannerSettings = Mock(PlannerSettings)

      generatorParameters.getPlannerSettings() >> plannerSettings
      plannerSettings.getLimitShiftToMaxShift() >> false

      distributorTestValidation = new DistributorTestValidation();
   }

   def "testing array with 10 minute period lengths in a 24 hour span"() {
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 10)
      distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      when:
      middleWorkDistributor.populateArrayWithWorkMinutes(totalWork, generatorParameters, dateTimeRangeWithPeriodLength, distributionArray);

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF10
      distributionArray.get(47).dateTime == LocalDateTime.of(2013, 7, 24, 7, 50)
      distributionArray.get(47).valuePerPeriod == 0
      distributionArray.get(48).dateTime == LocalDateTime.of(2013, 7, 24, 8, 0)
      distributionArray.get(48).valuePerPeriod == minutesInPeriod0
      distributionArray.get(52).dateTime == LocalDateTime.of(2013, 7, 24, 8, 40)
      distributionArray.get(52).valuePerPeriod == minutesInPeriod1
      distributionArray.get(72).dateTime == LocalDateTime.of(2013, 7, 24, 12, 0)
      distributionArray.get(72).valuePerPeriod == minutesInMiddle
      distributionArray.get(73).dateTime == LocalDateTime.of(2013, 7, 24, 12, 10)
      distributionArray.get(73).valuePerPeriod == minutesInPeriod2
      distributionArray.get(91).dateTime == LocalDateTime.of(2013, 7, 24, 15, 10)
      distributionArray.get(91).valuePerPeriod == minutesInPeriod3
      distributionArray.get(96).dateTime == LocalDateTime.of(2013, 7, 24, 16, 0)
      distributionArray.get(96).valuePerPeriod == 0
      totalWork == distributorTestValidation.totalItems(distributionArray)

      where:
      totalWork | minutesInPeriod0 | minutesInPeriod1 | minutesInMiddle | minutesInPeriod2 | minutesInPeriod3
      390       | 0                | 10               | 10              | 10               | 0
      480       | 10               | 10               | 10              | 10               | 10
      540       | 10               | 10               | 20              | 20               | 10
      1000      | 20               | 20               | 30              | 30               | 20
   }

   def "testing array with 10 minute period lengths in a 48 hour span"() {
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange48, 10)
      distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      when:
      middleWorkDistributor.populateArrayWithWorkMinutes(totalWork, generatorParameters, dateTimeRangeWithPeriodLength, distributionArray);

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF10
      distributionArray.get(137).dateTime == LocalDateTime.of(2013, 7, 24, 22, 50)
      distributionArray.get(137).valuePerPeriod == 0
      distributionArray.get(138).dateTime == LocalDateTime.of(2013, 7, 24, 23, 0)
      distributionArray.get(138).valuePerPeriod == minutesInPeriod0
      distributionArray.get(139).dateTime == LocalDateTime.of(2013, 7, 24, 23, 10)
      distributionArray.get(139).valuePerPeriod == minutesInPeriod1
      distributionArray.get(162).dateTime == LocalDateTime.of(2013, 7, 25, 3, 0)
      distributionArray.get(162).valuePerPeriod == minutesInMiddle
      distributionArray.get(163).dateTime == LocalDateTime.of(2013, 7, 25, 3, 10)
      distributionArray.get(163).valuePerPeriod == minutesInPeriod2
      distributionArray.get(185).dateTime == LocalDateTime.of(2013, 7, 25, 6, 50)
      distributionArray.get(185).valuePerPeriod == minutesInPeriod3
      distributionArray.get(186).dateTime == LocalDateTime.of(2013, 7, 25, 7, 0)
      distributionArray.get(186).valuePerPeriod == 0
      totalWork == distributorTestValidation.totalItems(distributionArray)

      where:
      totalWork | minutesInPeriod0 | minutesInPeriod1 | minutesInMiddle | minutesInPeriod2 | minutesInPeriod3
      390       | 0                | 0                | 10              | 10               | 0
      480       | 10               | 10               | 10              | 10               | 10
      540       | 10               | 10               | 20              | 20               | 10
      1000      | 20               | 20               | 30              | 30               | 20
   }

   def "testing array with 15 minute period lengths in a 24 hour span"() {
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 15)
      distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      when:
      middleWorkDistributor.populateArrayWithWorkMinutes(totalWork, generatorParameters, dateTimeRangeWithPeriodLength, distributionArray);

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF15
      distributionArray.get(31).dateTime == LocalDateTime.of(2013, 7, 24, 7, 45)
      distributionArray.get(31).valuePerPeriod == 0
      distributionArray.get(32).dateTime == LocalDateTime.of(2013, 7, 24, 8, 0)
      distributionArray.get(32).valuePerPeriod == minutesInPeriod0
      distributionArray.get(35).dateTime == LocalDateTime.of(2013, 7, 24, 8, 45)
      distributionArray.get(35).valuePerPeriod == minutesInPeriod1
      distributionArray.get(48).dateTime == LocalDateTime.of(2013, 7, 24, 12, 0)
      distributionArray.get(48).valuePerPeriod == minutesInMiddle
      distributionArray.get(49).dateTime == LocalDateTime.of(2013, 7, 24, 12, 15)
      distributionArray.get(49).valuePerPeriod == minutesInPeriod2
      distributionArray.get(63).dateTime == LocalDateTime.of(2013, 7, 24, 15, 45)
      distributionArray.get(63).valuePerPeriod == minutesInPeriod3
      distributionArray.get(64).dateTime == LocalDateTime.of(2013, 7, 24, 16, 0)
      distributionArray.get(64).valuePerPeriod == 0
      totalWork == distributorTestValidation.totalItems(distributionArray)

      where:
      totalWork | minutesInPeriod0 | minutesInPeriod1 | minutesInMiddle | minutesInPeriod2 | minutesInPeriod3
      420       | 0                | 15               | 15              | 15               | 0
      480       | 15               | 15               | 15              | 15               | 15
      540       | 15               | 15               | 30              | 30               | 15
      1000      | 30               | 30               | 45              | 30               | 30
   }

   def "testing array with 15 minute period lengths in a 48 hour span"() {
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange48, 15)
      distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      when:
      middleWorkDistributor.populateArrayWithWorkMinutes(totalWork, generatorParameters, dateTimeRangeWithPeriodLength, distributionArray);

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF15
      distributionArray.get(91).dateTime == LocalDateTime.of(2013, 7, 24, 22, 45)
      distributionArray.get(91).valuePerPeriod == 0
      distributionArray.get(92).dateTime == LocalDateTime.of(2013, 7, 24, 23, 0)
      distributionArray.get(92).valuePerPeriod == minutesInPeriod0
      distributionArray.get(95).dateTime == LocalDateTime.of(2013, 7, 24, 23, 45)
      distributionArray.get(95).valuePerPeriod == minutesInPeriod1
      distributionArray.get(108).dateTime == LocalDateTime.of(2013, 7, 25, 3, 0)
      distributionArray.get(108).valuePerPeriod == minutesInMiddle
      distributionArray.get(109).dateTime == LocalDateTime.of(2013, 7, 25, 3, 15)
      distributionArray.get(109).valuePerPeriod == minutesInPeriod2
      distributionArray.get(123).dateTime == LocalDateTime.of(2013, 7, 25, 6, 45)
      distributionArray.get(123).valuePerPeriod == minutesInPeriod3
      distributionArray.get(124).dateTime == LocalDateTime.of(2013, 7, 25, 7, 0)
      distributionArray.get(124).valuePerPeriod == 0

      totalWork == distributorTestValidation.totalItems(distributionArray)

      where:
      totalWork | minutesInPeriod0 | minutesInPeriod1 | minutesInMiddle | minutesInPeriod2 | minutesInPeriod3
      420       | 0                | 15               | 15              | 15               | 0
      480       | 15               | 15               | 15              | 15               | 15
      540       | 15               | 15               | 30              | 30               | 15
      1000      | 30               | 30               | 45              | 30               | 30
   }

   def "testing array with 30 minute period lengths in a 24 hour span"() {
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange24, 30)
      distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      when:
      middleWorkDistributor.populateArrayWithWorkMinutes(totalWork, generatorParameters, dateTimeRangeWithPeriodLength, distributionArray);

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      distributionArray.get(15).dateTime == LocalDateTime.of(2013, 7, 24, 7, 30)
      distributionArray.get(15).valuePerPeriod == 0
      distributionArray.get(16).dateTime == LocalDateTime.of(2013, 7, 24, 8, 0)
      distributionArray.get(16).valuePerPeriod == minutesInPeriod0
      distributionArray.get(17).dateTime == LocalDateTime.of(2013, 7, 24, 8, 30)
      distributionArray.get(17).valuePerPeriod == minutesInPeriod1
      distributionArray.get(23).dateTime == LocalDateTime.of(2013, 7, 24, 11, 30)
      distributionArray.get(23).valuePerPeriod == minutesInMiddle
      distributionArray.get(24).dateTime == LocalDateTime.of(2013, 7, 24, 12, 0)
      distributionArray.get(24).valuePerPeriod == minutesInPeriod2
      distributionArray.get(31).dateTime == LocalDateTime.of(2013, 7, 24, 15, 30)
      distributionArray.get(31).valuePerPeriod == minutesInPeriod3
      distributionArray.get(32).dateTime == LocalDateTime.of(2013, 7, 24, 16, 0)
      distributionArray.get(32).valuePerPeriod == 0
      totalWork == distributorTestValidation.totalItems(distributionArray)

      where:
      totalWork | minutesInPeriod0 | minutesInPeriod1 | minutesInMiddle | minutesInPeriod2 | minutesInPeriod3
      390       | 0                | 30               | 30              | 30               | 0
      480       | 30               | 30               | 30              | 30               | 30
      540       | 30               | 30               | 60              | 60               | 30
      1000      | 60               | 60               | 90              | 70               | 60
   }

   def "testing array with 30 minute period lengths in a 48 hour span"() {
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange48, 30)
      distributionArray = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)

      when:
      middleWorkDistributor.populateArrayWithWorkMinutes(totalWork, generatorParameters, dateTimeRangeWithPeriodLength, distributionArray);

      then:
      distributionArray.size() == PlannerArraySizeConstants.TWODAYSOF30
      distributionArray.get(45).dateTime == LocalDateTime.of(2013, 7, 24, 22, 30)
      distributionArray.get(45).valuePerPeriod == 0
      distributionArray.get(46).dateTime == LocalDateTime.of(2013, 7, 24, 23, 0)
      distributionArray.get(46).valuePerPeriod == minutesInPeriod0
      distributionArray.get(48).dateTime == LocalDateTime.of(2013, 7, 25, 0, 0)
      distributionArray.get(48).valuePerPeriod == minutesInPeriod1
      distributionArray.get(53).dateTime == LocalDateTime.of(2013, 7, 25, 2, 30)
      distributionArray.get(53).valuePerPeriod == minutesInMiddle
      distributionArray.get(54).dateTime == LocalDateTime.of(2013, 7, 25, 3, 0)
      distributionArray.get(54).valuePerPeriod == minutesInPeriod2
      distributionArray.get(61).dateTime == LocalDateTime.of(2013, 7, 25, 6, 30)
      distributionArray.get(61).valuePerPeriod == minutesInPeriod3
      distributionArray.get(62).dateTime == LocalDateTime.of(2013, 7, 25, 7, 0)
      distributionArray.get(62).valuePerPeriod == 0
      totalWork == distributorTestValidation.totalItems(distributionArray)

      where:
      totalWork | minutesInPeriod0 | minutesInPeriod1 | minutesInMiddle | minutesInPeriod2 | minutesInPeriod3
      390       | 0                | 30               | 30              | 30               | 0
      480       | 30               | 30               | 30              | 30               | 30
      540       | 30               | 30               | 60              | 60               | 30
      1000      | 60               | 60               | 90              | 70               | 60
   }
}
