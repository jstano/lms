package com.stano.planner.engine.workcontent.simplenonflowed

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentPlannerSettings
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.LaborLevel
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.WorkContent
import com.stano.planner.engine.entities.WorkContentType
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.unifocus.framework.datetimerange.DateTimeRange
import spock.lang.Specification

import java.time.LocalDate

import static com.stano.planner.testutils.DateTimeTestUtils.ldt
import static com.stano.planner.testutils.DateTimeTestUtils.lt

public class SimpleNonFlowedWorkContentCreatorTest extends Specification {

   def laborLevel = new LaborLevel(job: true)
   def property = new Property(id: 5)
   def job = new Assignment(id: 101, property: property, level: laborLevel)
   def assignment = new Assignment(id: 202, level: null, parentAssignment: job)
   def standardSet = new StandardSet(id:55)
   def plannerSettings = new AssignmentPlannerSettings(minShift: 4.0, maxShift: 8.0, standardSet: standardSet, periodLength: 15)
   def assignmentShift = new AssignmentShift()
   def assignmentShiftDetail = new AssignmentShiftDetail(startTime: lt(7, 0), endTime: lt(17, 0))
   def plannerModel = new PlannerModel(plannerMode: PlannerMode.PROJECTED)
   LocalDate shiftDate = LocalDate.of()

   def "when shift length is less than or equals the max shift then all shifts are created the same"() {

      def workContentCreator = new SimpleNonFlowedWorkContentCreator();

      assignmentShiftDetail.startTime= shiftStartTime
      assignmentShiftDetail.endTime = shiftEndTime

      def simpleNonFlowedCalculationResult = new SimpleNonFlowedCalculationResult()
      simpleNonFlowedCalculationResult.numberOfFullTimeShifts = fullShifts
      simpleNonFlowedCalculationResult.remainingWorkHours = 0
      simpleNonFlowedCalculationResult.assignmentShift = assignmentShift
      simpleNonFlowedCalculationResult.job = assignment
      LocalDate shiftDate = LocalDate.of()
      simpleNonFlowedCalculationResult.setShiftDate(shiftDate)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)

      expect:
      List<WorkContent> workContentList = workContentCreator.generateWorkContentRecords(simpleNonFlowedCalculationResult, generatorParameters)

      and:
      workContentList.size() == fullShifts * 2

      validateCommonConditions(workContentList)

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, shiftStartTime)) && wc.shiftType == PlanType.ORIGINAL}.size() == fullShifts
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, shiftEndTime)) && wc.shiftType == PlanType.ORIGINAL}.size() == fullShifts

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, shiftStartTime)) && wc.shiftType == PlanType.FORECAST}.size() == fullShifts
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, shiftEndTime)) && wc.shiftType == PlanType.FORECAST}.size() == fullShifts

      where:
      fullShifts | shiftStartTime | shiftEndTime
      28         | lt(7, 0)       | lt(15, 0)
      10         | lt(9, 0)       | lt(14, 0)
   }

   def "when shift length is longer than the max shift. Half the required full shifts should start at the beginning and half at the end."() {

      def workContentCreator = new SimpleNonFlowedWorkContentCreator();

      def simpleNonFlowedCalculationResult = new SimpleNonFlowedCalculationResult()
      simpleNonFlowedCalculationResult.numberOfFullTimeShifts = 28
      simpleNonFlowedCalculationResult.remainingWorkHours = 0
      simpleNonFlowedCalculationResult.assignmentShift = assignmentShift
      simpleNonFlowedCalculationResult.job = assignment

      simpleNonFlowedCalculationResult.setShiftDate(shiftDate)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)

      expect:
      List<WorkContent> workContentList = workContentCreator.generateWorkContentRecords(simpleNonFlowedCalculationResult, generatorParameters)

      and:
      workContentList.size() == 56

      validateCommonConditions(workContentList)

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, 7, 0)) && wc.shiftType == PlanType.ORIGINAL}.size() == 14
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, 15, 0)) && wc.shiftType == PlanType.ORIGINAL}.size() == 14

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, 9, 0)) && wc.shiftType == PlanType.ORIGINAL}.size() == 14
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, 17, 0)) && wc.shiftType == PlanType.ORIGINAL}.size() == 14

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, 7, 0)) && wc.shiftType == PlanType.FORECAST}.size() == 14
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, 15, 0)) && wc.shiftType == PlanType.FORECAST}.size() == 14

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, 9, 0)) && wc.shiftType == PlanType.FORECAST}.size() == 14
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, 17, 0)) && wc.shiftType == PlanType.FORECAST}.size() == 14
   }


   def "when a work content for remaining hours needs to be created - the work will start at the begining of the configured shift."() {

      def workContentCreator = new SimpleNonFlowedWorkContentCreator();

      def simpleNonFlowedCalculationResult = new SimpleNonFlowedCalculationResult()
      simpleNonFlowedCalculationResult.numberOfFullTimeShifts = 0
      simpleNonFlowedCalculationResult.remainingWorkHours = 4.5
      simpleNonFlowedCalculationResult.assignmentShift = assignmentShift
      simpleNonFlowedCalculationResult.job = assignment

      simpleNonFlowedCalculationResult.setShiftDate(shiftDate)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)

      expect:
      List<WorkContent> workContentList = workContentCreator.generateWorkContentRecords(simpleNonFlowedCalculationResult, generatorParameters)

      and:
      workContentList.size() == 2

      validateCommonConditions(workContentList)

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, 7, 0)) && wc.shiftType == PlanType.ORIGINAL}.size() == 1
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, 11, 30)) && wc.shiftType == PlanType.ORIGINAL}.size() == 1

      workContentList.findAll {wc -> wc.preferredStartDateTime.equals(ldt(shiftDate, 7, 0)) && wc.shiftType == PlanType.FORECAST}.size() == 1
      workContentList.findAll {wc -> wc.latestEndDateTime.equals(ldt(shiftDate, 11, 30)) && wc.shiftType == PlanType.FORECAST}.size() == 1
   }

   void validateCommonConditions(List<WorkContent> workContents) {

      workContents.forEach {
         assert it.job.getID() == job.getID()
         assert it.assignment.getID() == assignment.getID()
         assert it.property.getID() == property.getID()
         assert it.workContentType == WorkContentType.NON_EVENT_RELATED
         assert it.shiftDate == shiftDate
         assert it.earliestStartDateTime == it.preferredStartDateTime
         assert it.earliestStartDateTime == it.calculatedStartDateTime
         assert it.calculatedHours == DateTimeRange.of(it.earliestStartDateTime, it.latestEndDateTime).getDuration().getFractionalHours()
         assert it.adjustedHours == DateTimeRange.of(it.earliestStartDateTime, it.latestEndDateTime).getDuration().getFractionalHours()
         assert !it.locked
      }
   }
}
