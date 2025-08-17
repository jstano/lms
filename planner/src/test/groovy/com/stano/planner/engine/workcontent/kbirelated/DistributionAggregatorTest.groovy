package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorTestValidation
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.BeginningWorkSpreader
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.EndingWorkSpreader
import com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders.EvenWorkSpreader
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import com.unifocus.framework.numbers.Numbers
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime

public class DistributionAggregatorTest extends Specification {

//   void testAggregate() {
//
//   }

   def distributorTestValidation
   def dateTimeRangeWithPeriodLength
   def distributionItemListCreator = new DistributionItemListCreator();
   def beginningSpreader
   def endingWorkSpreader
   def evenWorkSpreader
   def distributionAggregator = new DistributionAggregator();
   def generatorParameters
   def plannerSettings
   def dateTimeRange

   def setup() {
      distributorTestValidation = new DistributorTestValidation()
      beginningSpreader = new BeginningWorkSpreader()
      endingWorkSpreader = new EndingWorkSpreader()
      evenWorkSpreader = new EvenWorkSpreader()
      def standardSet = Mock(StandardSet)
      def assignment = Mock(Assignment)
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)
      def plannerModel = Mock(PlannerModel)
      plannerSettings = Mock(PlannerSettings)
      plannerModel.getStandardSet() >> standardSet

      plannerSettings.getLimitShiftToMaxShift() >> false

      generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 7, 24), assignmentShiftDetail)
      generatorParameters.plannerSettings >> plannerSettings

      def distributionItemListCreator = new DistributionItemListCreator()

      distributionAggregator.distributionItemListCreator = distributionItemListCreator
   }

   def "test aggregating one BeginningSpreader array"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      dateTimeRange = new DateTimeRange(startDateTime, endDateTime)
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      beginningSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength, array1);
      distributorResults.add(array1);
      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(array1)

      where:
      totalWork | array1Work | periodLength | arraySize                             | startDateTime      | endDateTime
      420       | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30 | get8amStartDate()  | get4pmEndDate()
      420       | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30 | get11amStartDate() | get7amEndDate()
      420       | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30 | get8amStartDate()  | getNoonEndDate()
   }

   def "test aggregating one EndingWorkSpreader array"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      dateTimeRange = new DateTimeRange(startDateTime, endDateTime)
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      endingWorkSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength, array1);
      distributorResults.add(array1);
      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(array1)

      where:
      totalWork | array1Work | periodLength | arraySize                             | startDateTime      | endDateTime
      420       | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30 | get8amStartDate()  | get4pmEndDate()
      420       | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30 | get11amStartDate() | get7amEndDate()
      420       | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30 | get8amStartDate()  | getNoonEndDate()
      420       | 420        | 15           | PlannerArraySizeConstants.TWODAYSOF15 | get8amStartDate()  | get4pmEndDate()
      420       | 420        | 10           | PlannerArraySizeConstants.TWODAYSOF10 | get8amStartDate()  | get4pmEndDate()
   }

   def "test aggregating two BeginningSpreader arrays"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      dateTimeRange = new DateTimeRange(get8amStartDate(), get4pmEndDate())
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      beginningSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength, array1);
      distributorResults.add(array1);

      beginningSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength, array2);
      distributorResults.add(array2);

      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(results)

      where:
      totalWork | array1Work | array2Work | periodLength | arraySize
      840       | 420        | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      1000      | 500        | 500        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      840       | 420        | 420        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      1000      | 500        | 500        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      840       | 420        | 420        | 10           | PlannerArraySizeConstants.TWODAYSOF10
      1000      | 500        | 500        | 10           | PlannerArraySizeConstants.TWODAYSOF10
   }

   def "test aggregating two EndingSpreader arrays"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      dateTimeRange = new DateTimeRange(get8amStartDate(), get4pmEndDate())
      dateTimeRangeWithPeriodLength = new DateTimeRangeWithPeriodLength(dateTimeRange, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength)
      endingWorkSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength, array1);
      distributorResults.add(array1);

      endingWorkSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength, array2);
      distributorResults.add(array2);

      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(results)

      where:
      totalWork | array1Work | array2Work | periodLength | arraySize
      840       | 420        | 420        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      1000      | 500        | 500        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      840       | 420        | 420        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      1000      | 500        | 500        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      840       | 420        | 420        | 10           | PlannerArraySizeConstants.TWODAYSOF10
      1000      | 500        | 500        | 10           | PlannerArraySizeConstants.TWODAYSOF10

   }

   def "test aggregating two arrays with different times"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      def dateTimeRange1 = new DateTimeRange(get8amStartDate(), get4pmEndDate())
      def dateTimeRangeWithPeriodLength1 = new DateTimeRangeWithPeriodLength(dateTimeRange1, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength1)
      endingWorkSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength1, array1);
      distributorResults.add(array1);

      def dateTimeRange2 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength2 = new DateTimeRangeWithPeriodLength(dateTimeRange2, periodLength)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength2)
      endingWorkSpreader.populateArrayWithWorkMinutes(array2Work, generatorParameters, dateTimeRangeWithPeriodLength2, array2);
      distributorResults.add(array2);

      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(results)

      where:
      totalWork | array1Work | array2Work | periodLength | arraySize
      1220      | 420        | 800        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      1000      | 500        | 500        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      840       | 420        | 420        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      1000      | 500        | 500        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      840       | 420        | 420        | 10           | PlannerArraySizeConstants.TWODAYSOF10
      1000      | 500        | 500        | 10           | PlannerArraySizeConstants.TWODAYSOF10
   }

   def "test aggregating two arrays with different times and different spreaders"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      def dateTimeRange1 = new DateTimeRange(get8amStartDate(), get4pmEndDate())
      def dateTimeRangeWithPeriodLength1 = new DateTimeRangeWithPeriodLength(dateTimeRange1, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength1)
      beginningSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength1, array1);
      distributorResults.add(array1);

      def dateTimeRange2 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength2 = new DateTimeRangeWithPeriodLength(dateTimeRange2, periodLength)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength2)
      endingWorkSpreader.populateArrayWithWorkMinutes(array2Work, generatorParameters, dateTimeRangeWithPeriodLength2, array2);
      distributorResults.add(array2);

      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(results)

      where:
      totalWork | array1Work | array2Work | periodLength | arraySize
      1220      | 420        | 800        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      1000      | 500        | 500        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      840       | 420        | 420        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      1000      | 500        | 500        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      840       | 420        | 420        | 10           | PlannerArraySizeConstants.TWODAYSOF10
      1000      | 500        | 500        | 10           | PlannerArraySizeConstants.TWODAYSOF10
   }

   def "test aggregating three arrays with different times and different spreaders"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      def dateTimeRange1 = new DateTimeRange(get8amStartDate(), get4pmEndDate())
      def dateTimeRangeWithPeriodLength1 = new DateTimeRangeWithPeriodLength(dateTimeRange1, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength1)
      beginningSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength1, array1);
      distributorResults.add(array1);

      def dateTimeRange2 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength2 = new DateTimeRangeWithPeriodLength(dateTimeRange2, periodLength)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength2)
      endingWorkSpreader.populateArrayWithWorkMinutes(array2Work, generatorParameters, dateTimeRangeWithPeriodLength2, array2);
      distributorResults.add(array2);

      def dateTimeRange3 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength3 = new DateTimeRangeWithPeriodLength(dateTimeRange3, periodLength)
      def array3 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength3)
      evenWorkSpreader.populateArrayWithWorkMinutes(array3Work, generatorParameters, dateTimeRangeWithPeriodLength3, array3);
      distributorResults.add(array3);

      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == Numbers.round(distributorTestValidation.totalItems(results), 0)

      where:
      totalWork | array1Work | array2Work | array3Work | periodLength | arraySize
      1320.0    | 420        | 800        | 100        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      1100.0    | 500        | 500        | 100        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      940.0     | 420        | 420        | 100        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      1100.0    | 500        | 500        | 100        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      940.0     | 420        | 420        | 100        | 10           | PlannerArraySizeConstants.TWODAYSOF10
      1100.0    | 500        | 500        | 100        | 10           | PlannerArraySizeConstants.TWODAYSOF10
   }

   def "test aggregating four arrays with different times and different spreaders"() {
      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      def dateTimeRange1 = new DateTimeRange(get8amStartDate(), get4pmEndDate())
      def dateTimeRangeWithPeriodLength1 = new DateTimeRangeWithPeriodLength(dateTimeRange1, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength1)
      beginningSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength1, array1);
      distributorResults.add(array1);

      def dateTimeRange2 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength2 = new DateTimeRangeWithPeriodLength(dateTimeRange2, periodLength)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength2)
      endingWorkSpreader.populateArrayWithWorkMinutes(array2Work, generatorParameters, dateTimeRangeWithPeriodLength2, array2);
      distributorResults.add(array2);

      def dateTimeRange3 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength3 = new DateTimeRangeWithPeriodLength(dateTimeRange3, periodLength)
      def array3 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength3)
      evenWorkSpreader.populateArrayWithWorkMinutes(array3Work, generatorParameters, dateTimeRangeWithPeriodLength3, array3);
      distributorResults.add(array3);

      def dateTimeRange4 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength4 = new DateTimeRangeWithPeriodLength(dateTimeRange4, periodLength)
      def array4 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength4)
      evenWorkSpreader.populateArrayWithWorkMinutes(array4Work, generatorParameters, dateTimeRangeWithPeriodLength4, array4);
      distributorResults.add(array4);

      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, distributorResults)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(results)

      where:
      totalWork | array1Work | array2Work | array3Work | array4Work | periodLength | arraySize
      1370      | 420        | 800        | 100        | 50         | 30           | PlannerArraySizeConstants.TWODAYSOF30
      1150      | 500        | 500        | 100        | 50         | 30           | PlannerArraySizeConstants.TWODAYSOF30
      990       | 420        | 420        | 100        | 50         | 15           | PlannerArraySizeConstants.TWODAYSOF15
      1150      | 500        | 500        | 100        | 50         | 15           | PlannerArraySizeConstants.TWODAYSOF15
      990       | 420        | 420        | 100        | 50         | 10           | PlannerArraySizeConstants.TWODAYSOF10
      1150      | 500        | 500        | 100        | 50         | 10           | PlannerArraySizeConstants.TWODAYSOF10
   }


   def "test aggregating two separate arrays"() {

      def dateTimeRange1 = new DateTimeRange(get8amStartDate(), get4pmEndDate())
      def dateTimeRangeWithPeriodLength1 = new DateTimeRangeWithPeriodLength(dateTimeRange1, periodLength)
      def array1 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength1)
      beginningSpreader.populateArrayWithWorkMinutes(array1Work, generatorParameters, dateTimeRangeWithPeriodLength1, array1);

      def dateTimeRange2 = new DateTimeRange(get1pmStartDate(), get9pmEndDate())
      def dateTimeRangeWithPeriodLength2 = new DateTimeRangeWithPeriodLength(dateTimeRange2, periodLength)
      def array2 = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength2)
      endingWorkSpreader.populateArrayWithWorkMinutes(array2Work, generatorParameters, dateTimeRangeWithPeriodLength2, array2);

      plannerSettings.getPeriodLength() >> periodLength

      when:
      def results = distributionAggregator.aggregate(generatorParameters, array1, array2)

      then:
      results.size() == arraySize
      totalWork == distributorTestValidation.totalItems(results)

      where:
      totalWork | array1Work | array2Work | periodLength | arraySize
      1220      | 420        | 800        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      1000      | 500        | 500        | 30           | PlannerArraySizeConstants.TWODAYSOF30
      840       | 420        | 420        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      1000      | 500        | 500        | 15           | PlannerArraySizeConstants.TWODAYSOF15
      840       | 420        | 420        | 10           | PlannerArraySizeConstants.TWODAYSOF10
      1000      | 500        | 500        | 10           | PlannerArraySizeConstants.TWODAYSOF10
   }

   def get8amStartDate() {
      return LocalDateTime.of(2013, 7, 24, 8, 0)
   }

   def get7amEndDate() {
      LocalDateTime.of(2013, 7, 24, 7, 00)
   }

   def getNoonEndDate() {
      return LocalDateTime.of(2013, 7, 24, 12, 00)
   }

   def get4pmEndDate() {
      return LocalDateTime.of(2013, 7, 24, 16, 0)
   }

   def get11amStartDate() {
      return LocalDateTime.of(2013, 7, 24, 11, 0)
   }

   def get1pmStartDate() {
      return LocalDateTime.of(2013, 7, 24, 13, 0)
   }

   def get9pmEndDate() {
      return LocalDateTime.of(2013, 7, 24, 21, 0)
   }
}
