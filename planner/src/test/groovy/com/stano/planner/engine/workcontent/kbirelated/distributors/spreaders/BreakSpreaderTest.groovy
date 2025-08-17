package com.stano.planner.engine.workcontent.kbirelated.distributors.spreaders

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.InheritedPlannerSettings
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength
import spock.lang.Specification

import java.time.LocalDate

class BreakSpreaderTest extends Specification {

   PlannerSettings plannerSettings = new InheritedPlannerSettings(periodLength: 15, maxShift: 8.0, limitShiftToMaxShift: true, roundingThresholdAboveOne: 0.0,
                                                                  roundingThresholdBelowOne: 0.0)
   PlannerModel plannerModel = new PlannerModel()
   Assignment assignment = new Assignment()
   LocalDate shiftDate = ld(2015, 12, 16)
   AssignmentShiftDetail assignmentShiftDetail = new AssignmentShiftDetail(startTime: lt(3, 0), endTime: lt(11, 0))
   GeneratorParameters generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)
   BeginningWorkSpreader beginningWorkSpreader = new BeginningWorkSpreader()
   MiddleWorkSpreader middleWorkSpreader = new MiddleWorkSpreader()
   EndingWorkSpreader endingWorkSpreader = new EndingWorkSpreader()
   EvenWorkSpreader evenWorkSpreader = new EvenWorkSpreader()
   DistributionItemListCreator distributionItemListCreator = new DistributionItemListCreator()
   def dateTimeRangeWithPeriod = DateTimeRangeWithPeriodLength.of(dtr(ldt(shiftDate, assignmentShiftDetail.startTime), ldt(shiftDate, assignmentShiftDetail.endTime)), plannerSettings.periodLength)
   def BreakSpreader = new BreakSpreader()

   def setup() {
      BreakSpreader.beginningWorkSpreader = beginningWorkSpreader
      BreakSpreader.middleWorkSpreader = middleWorkSpreader
      BreakSpreader.endingWorkSpreader = endingWorkSpreader
      BreakSpreader.evenWorkSpreader = evenWorkSpreader

   }

   def "no existing work, so work to be allocated will need to create new shifts based on the default flow from the planner settings"() {
      given: "a default Flow setup"
      plannerSettings.defaultNonFlowedDistributionMethod = defaultFlow

      and: "an array that will contain the results"
      List<DistributionItem> spreadArray = distributionItemListCreator.createArray(generatorParameters)

      when: "the spreader is asked to spread the minutes with no exisitng work array provided"
      BreakSpreader.populateArrayWithWorkMinutes(minutesToFlow, generatorParameters, dateTimeRangeWithPeriod, spreadArray)

      then: "The break time is added solely based on the Default Flow Pattern"
      spreadArray.size() == 192

      0.upto(resultStartIndex - 1, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })
      resultStartIndex.upto(resultEndIndex, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == resultMinutes
      })
      (resultEndIndex + 1).upto(191, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })

      where:
      defaultFlow | minutesToFlow | resultStartIndex | resultEndIndex | resultMinutes
      BEGINNING   | 75            | 12               | 16             | 15
      END         | 75            | 39               | 43             | 15
      MIDDLE      | 75            | 25               | 29             | 15
      EVEN        | 64            | 12               | 43             | 2
   }

   def "existing work, but there is no open time at the end of the shift.  Add all the break work using the Default spreader "() {

      given: "a default Flow setup"
      plannerSettings.defaultNonFlowedDistributionMethod = defaultFlow

      and: "an array that will contain the results"
      List<DistributionItem> spreadArray = distributionItemListCreator.createArray(generatorParameters)

      and: "an array that contains the existing work, but there is not room left at the end of the shift to accomodate any of the break"
      List<DistributionItem> existingWork = distributionItemListCreator.createArray(generatorParameters)
      existingWork.get(43).addToPeriodValue(28)

      when: "the spreader is asked to spread the work"
      BreakSpreader.populateArrayWithWorkMinutes(minutesToFlow, generatorParameters, dateTimeRangeWithPeriod, spreadArray, existingWork)

      then: "all the break work is spread based on the default spreader"
      spreadArray.size() == 192

      0.upto(resultStartIndex - 1, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })
      resultStartIndex.upto(resultEndIndex, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == resultMinutes
      })
      (resultEndIndex + 1).upto(191, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })

      where:
      defaultFlow | minutesToFlow | resultStartIndex | resultEndIndex | resultMinutes
      BEGINNING   | 75            | 12               | 16             | 15
      END         | 75            | 39               | 43             | 15
      MIDDLE      | 75            | 25               | 29             | 15
      EVEN        | 64            | 12               | 43             | 2
   }

   def "existing work that has enough open time at the end of the shift to absorb it all."() {
      given: "an array that will contain the results"
      List<DistributionItem> spreadArray = distributionItemListCreator.createArray(generatorParameters)

      and: "an array that contains the existing work - with 3 open periods at the end"
      List<DistributionItem> existingWork = distributionItemListCreator.createArray(generatorParameters)
      existingWork.get(40).addToPeriodValue(2.4)

      when: "the spreader is asked to spread the work"
      BreakSpreader.populateArrayWithWorkMinutes(40, generatorParameters, dateTimeRangeWithPeriod, spreadArray, existingWork)

      then: "all the work is spread out based on what is available in the open shift time"
      spreadArray.size() == 192

      0.upto(40, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })

      assert spreadArray.get(41).period == 41
      assert spreadArray.get(41).valuePerPeriod == 15

      assert spreadArray.get(42).period == 42
      assert spreadArray.get(42).valuePerPeriod == 15

      assert spreadArray.get(43).period == 43
      assert spreadArray.get(43).valuePerPeriod == 10

      44.upto(191, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })
   }

   def "existing work that has some open time at the end of the shift but not enough to absorb it all - balance flows based on the Default Flow"() {
      given: "a default Flow setup"
      plannerSettings.defaultNonFlowedDistributionMethod = BEGINNING

      and: "an array that will contain the results"
      List<DistributionItem> spreadArray = distributionItemListCreator.createArray(generatorParameters)

      and: "an array that contains the existing work - whit 3 open periods at the end"
      List<DistributionItem> existingWork = distributionItemListCreator.createArray(generatorParameters)
      existingWork.get(40).addToPeriodValue(2.4)

      when: "the spreader is asked to spread the work"
      BreakSpreader.populateArrayWithWorkMinutes(40, generatorParameters, dateTimeRangeWithPeriod, spreadArray, existingWork)

      then: "all the work is spread out based on what is available in the open shift time"
      spreadArray.size() == 192

      0.upto(40, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })

      assert spreadArray.get(41).period == 41
      assert spreadArray.get(41).valuePerPeriod == 15

      assert spreadArray.get(42).period == 42
      assert spreadArray.get(42).valuePerPeriod == 15

      assert spreadArray.get(43).period == 43
      assert spreadArray.get(43).valuePerPeriod == 10

      44.upto(191, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })
   }

   def "when there is more than a shifts worth of work, use fully open time in any of the shifts"() {
      given: "a default Flow setup"
      plannerSettings.defaultNonFlowedDistributionMethod = BEGINNING

      and: "an array that will contain the results"
      List<DistributionItem> spreadArray = distributionItemListCreator.createArray(generatorParameters)

      and: "an array that contains the existing work "
      List<DistributionItem> existingWork = buildComplexArray()

      when: "the spreader is asked to spread the work"
      BreakSpreader.populateArrayWithWorkMinutes(100, generatorParameters, dateTimeRangeWithPeriod, spreadArray, existingWork)

      then: "all the work is spread out based on what is available in the open shift time"
      spreadArray.size() == 192
      validateComplexResult(spreadArray)

   }

   def "when there is a partial period, use the rounding rules to see if it can be considered empty."() {
      given: "a default flow setup"
      plannerSettings.defaultNonFlowedDistributionMethod = BEGINNING

      and: "an array that will contain the results"
      List<DistributionItem> spreadArray = distributionItemListCreator.createArray(generatorParameters)

      and: "an array that contains existing work"
      List<DistributionItem> existingWork = distributionItemListCreator.createArray(generatorParameters)
      existingWork.get(41).addToPeriodValue(testWork[0])
      existingWork.get(42).addToPeriodValue(testWork[1])

      and: "the rounding thresholds are set"
      plannerSettings.roundingThresholdBelowOne = thresholdBelow1
      plannerSettings.roundingThresholdAboveOne = thresholdAbove1

      when: "the spreader is asked to spread the work"
      BreakSpreader.populateArrayWithWorkMinutes(breakTime, generatorParameters, dateTimeRangeWithPeriod, spreadArray, existingWork)

      then: "all the work is spread out based on what is available in the open shift time"
      spreadArray.size() == 192

      0.upto(41, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })

      assert spreadArray.get(42).period == 42
      assert spreadArray.get(42).valuePerPeriod == results[0]

      assert spreadArray.get(43).period == 43
      assert spreadArray.get(43).valuePerPeriod == results[1]

      44.upto(191, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })

      where:
      testWork | thresholdBelow1 | thresholdAbove1 | breakTime | results
      [15, 1]  | 0.0             | 0.2             | 15        | [0, 15]
      [15, 1]  | 0.1             | 0.2             | 15        | [15, 0]
      [15, 2]  | 0.1             | 0.2             | 15        | [0, 15]
      [30, 16] | 0.1             | 0.0             | 15        | [0, 15]
      [30, 17] | 0.1             | 0.2             | 15        | [15, 0]
      [30, 18] | 0.1             | 0.2             | 15        | [0, 15]
   }

   def buildComplexArray() {
      // existing work array will have work for the entire array
      //    however there will be work that will result in multiple shifts
      //    the work that creates the extra shifts will end early, so work time can be added to that
      //    but it cannot use a shift that has a gap (there is a gap between 38 and 40), so only 2 shifts allow to be used then
      List<DistributionItem> existingWork = distributionItemListCreator.createArray(generatorParameters)
      30.upto(35, {
         existingWork.get(it).addToPeriodValue(33)
      })
      36.upto(37, {
         existingWork.get(it).addToPeriodValue(25)
      })
      40.upto(43, {
         existingWork.get(it).addToPeriodValue(8)
      })
      return existingWork
   }

   void validateComplexResult(spreadArray) {
      0.upto(35, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })

      assert spreadArray.get(36).period == 36
      assert spreadArray.get(36).valuePerPeriod == 15

      assert spreadArray.get(37).period == 37
      assert spreadArray.get(37).valuePerPeriod == 15

      assert spreadArray.get(38).period == 38
      assert spreadArray.get(38).valuePerPeriod == 30

      assert spreadArray.get(39).period == 39
      assert spreadArray.get(39).valuePerPeriod == 30

      assert spreadArray.get(40).period == 40
      assert spreadArray.get(40).valuePerPeriod == 10

      41.upto(191, {
         assert spreadArray.get(it).period == it
         assert spreadArray.get(it).valuePerPeriod == 0
      })
   }
}
