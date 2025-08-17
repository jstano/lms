package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.main.PlannerModel
import spock.lang.Specification

import java.time.LocalDateTime

public class ExistingPlannedShiftMatcherTest extends Specification {

   def "if plannerModel has not existing planned shifts, then should return null"() {

      def job = new Assignment(ID: 101)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getScheduledPlannedShiftsForJob(job) >> []
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(job) >> []

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      def plannedShiftToMatch = Mock(PlannedShift)
      plannedShiftToMatch.getJob() >> job

      expect:
      existingPlannedShiftMatcher.findMatchingPlannedShift(plannerModel, plannedShiftToMatch) == null
   }

   def "if plannerModel has existing planned shifts but no match, then should return null"() {

      def job = new Assignment(ID: 101)
      def assignment = new Assignment(ID: 201)
      def startDateTime = LocalDateTime.of(2014, 1, 1, 8, 0)
      def endDateTime = LocalDateTime.of(2014, 1, 1, 15, 0)
      def planType1 = PlanType.FORECAST
      def planType2 = PlanType.GENERATED

      def existingPlannedShift = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType1)
      def plannedShiftToMatch = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType2)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getScheduledPlannedShiftsForJob(job) >> [existingPlannedShift]
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(job) >> []

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      expect:
      existingPlannedShiftMatcher.findMatchingPlannedShift(plannerModel, plannedShiftToMatch) == null
   }

   def "if plannerModel has existing planned shifts with a match, then should return matching shift"() {

      def job = new Assignment(ID: 101)
      def assignment = new Assignment(ID: 201)
      def startDateTime = LocalDateTime.of(2014, 1, 1, 8, 0)
      def endDateTime = LocalDateTime.of(2014, 1, 1, 15, 0)
      def planType = PlanType.FORECAST

      def existingPlannedShift = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType)
      def plannedShiftToMatch = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getScheduledPlannedShiftsForJob(job) >> [existingPlannedShift]
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(job) >> []

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      when:
      def result = existingPlannedShiftMatcher.findMatchingPlannedShift(plannerModel, plannedShiftToMatch)

      then:
      result == existingPlannedShift

      and:
      plannerModel.getScheduledPlannedShiftsForJob(job).size() == 0
   }

   def "if plannerModel has existing planned shifts having a pending request with a match, then should return matching shift"() {

      def job = new Assignment(ID: 101)
      def assignment = new Assignment(ID: 201)
      def startDateTime = LocalDateTime.of(2014, 1, 1, 8, 0)
      def endDateTime = LocalDateTime.of(2014, 1, 1, 15, 0)
      def planType = PlanType.FORECAST

      def existingPlannedShift = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType)
      def plannedShiftToMatch = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getScheduledPlannedShiftsForJob(job) >> []
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(job) >> [existingPlannedShift]

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      when:
      def result = existingPlannedShiftMatcher.findMatchingPlannedShift(plannerModel, plannedShiftToMatch)

      then:
      result == existingPlannedShift

      and:
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(job).size() == 0
   }

   def testJobMismatch() {

      def job1 = new Assignment(ID: 101)
      def job2 = new Assignment(ID: 102)

      def plannedShift1 = new PlannedShift(job: job1)
      def plannedShift2 = new PlannedShift(job: job2)

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      expect:
      existingPlannedShiftMatcher.plannedShiftsMatch(plannedShift1, plannedShift2) == false
   }

   def testAssignmentMismatch() {

      def job = new Assignment(ID: 101)
      def assignment1 = new Assignment(ID: 201)
      def assignment2 = new Assignment(ID: 202)

      def plannedShift1 = new PlannedShift(job: job, assignment: assignment1)
      def plannedShift2 = new PlannedShift(job: job, assignment: assignment2)

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      expect:
      existingPlannedShiftMatcher.plannedShiftsMatch(plannedShift1, plannedShift2) == false
   }

   def testStartDateTimeMismatch() {

      def job = new Assignment(ID: 101)
      def assignment = new Assignment(ID: 201)
      def startDateTime1 = LocalDateTime.of(2014, 1, 1, 8, 0)
      def startDateTime2 = LocalDateTime.of(2014, 1, 1, 9, 0)

      def plannedShift1 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime1)
      def plannedShift2 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime2)

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      expect:
      existingPlannedShiftMatcher.plannedShiftsMatch(plannedShift1, plannedShift2) == false
   }

   def testEndDateTimeMismatch() {

      def job = new Assignment(ID: 101)
      def assignment = new Assignment(ID: 201)
      def startDateTime = LocalDateTime.of(2014, 1, 1, 8, 0)
      def endDateTime1 = LocalDateTime.of(2014, 1, 1, 15, 0)
      def endDateTime2 = LocalDateTime.of(2014, 1, 1, 16, 0)

      def plannedShift1 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime1)
      def plannedShift2 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime2)

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      expect:
      existingPlannedShiftMatcher.plannedShiftsMatch(plannedShift1, plannedShift2) == false
   }

   def testShiftTypeMismatch() {

      def job = new Assignment(ID: 101)
      def assignment = new Assignment(ID: 201)
      def startDateTime = LocalDateTime.of(2014, 1, 1, 8, 0)
      def endDateTime = LocalDateTime.of(2014, 1, 1, 15, 0)
      def planType1 = PlanType.FORECAST
      def planType2 = PlanType.GENERATED

      def plannedShift1 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType1)
      def plannedShift2 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType2)

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      expect:
      existingPlannedShiftMatcher.plannedShiftsMatch(plannedShift1, plannedShift2) == false
   }

   def testPlannedShiftsMatch() {

      def job = new Assignment(ID: 101)
      def assignment = new Assignment(ID: 201)
      def startDateTime = LocalDateTime.of(2014, 1, 1, 8, 0)
      def endDateTime = LocalDateTime.of(2014, 1, 1, 15, 0)
      def planType = PlanType.FORECAST

      def plannedShift1 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType)
      def plannedShift2 = new PlannedShift(job: job, assignment: assignment, startDateTime: startDateTime, endDateTime: endDateTime, shiftType: planType)

      def existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()

      expect:
      existingPlannedShiftMatcher.plannedShiftsMatch(plannedShift1, plannedShift2) == true
   }
}
