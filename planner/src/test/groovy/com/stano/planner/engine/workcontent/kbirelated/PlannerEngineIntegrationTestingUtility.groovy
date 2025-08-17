package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.FlowPatternPeriod
import com.stano.planner.engine.entities.FlowPlan
import com.stano.planner.engine.entities.RecurringTaskStandard
import com.stano.planner.engine.entities.ShiftRelatedStandard

import java.time.LocalDate

public class PlannerEngineIntegrationTestingUtility {


   static AssignmentShift buildAssignmentAndShift(shiftNumber, startDateTime, endDateTime, standardSet, assignment, environment) {

      AssignmentShift assignmentShift = new AssignmentShift()
      assignmentShift.standardSet = standardSet
      assignmentShift.shiftName = "Shift" + shiftNumber
      assignmentShift.shiftNo = shiftNumber
      assignmentShift.assignment = assignment
      assignmentShift.shiftDetails.add(buildAssignmentShiftDetail(assignmentShift, environment, startDateTime, endDateTime))

      assignmentShift.setStandardSet(standardSet)
      assignment.shifts.add(assignmentShift)

      return assignmentShift
   }


   static AssignmentShiftDetail buildAssignmentShiftDetail(assignmentShift, environment, startTime, endTime) {
      AssignmentShiftDetail assignmentShiftDetail = new AssignmentShiftDetail()
      assignmentShiftDetail.assignmentShift = assignmentShift
      assignmentShiftDetail.environment = environment
      assignmentShiftDetail.startTime = startTime
      assignmentShiftDetail.endTime = endTime
      assignmentShiftDetail.hoursBefore = 1.0
      assignmentShiftDetail.hoursAfter = 2.0
      assignmentShiftDetail.minNumberOfShifts = 27
      assignmentShiftDetail.shiftGroupingForSameEvent = 15
      assignmentShiftDetail.weightingFactor = 39

      return assignmentShiftDetail
   }


   static ShiftRelatedStandard buildShiftRelatedStandard(distributionMethod, assignment, kbi, units, nfDistributionMethod, standardSet, workType) {
      def shiftRelatedStandard = new ShiftRelatedStandard()
      shiftRelatedStandard.setDistributionMethod(distributionMethod)
      shiftRelatedStandard.setStandardSet(standardSet)
      shiftRelatedStandard.setWorkType(workType)
      shiftRelatedStandard.setUnits(units)
      shiftRelatedStandard.setAssignment(assignment)
      shiftRelatedStandard.setAssignmentShift(assignment.getShifts().get(0))
      shiftRelatedStandard.setKbi(kbi)
      shiftRelatedStandard.nonFlowedDistributionMethod = nfDistributionMethod

      return shiftRelatedStandard
   }

   static ShiftRelatedStandard buildShiftRelatedStandard(
      distributionMethod,
      assignment,
      kbi,
      units,
      earliestTime,
      latestTime,
      standardSet,
      workType) {
      def shiftRelatedStandard = new ShiftRelatedStandard()
      shiftRelatedStandard.setDistributionMethod(distributionMethod)
      shiftRelatedStandard.setStandardSet(standardSet)
      shiftRelatedStandard.setWorkType(workType)
      shiftRelatedStandard.setUnits(units)
      shiftRelatedStandard.setAssignment(assignment)
      shiftRelatedStandard.setAssignmentShift(assignment.getShifts().get(0))
      shiftRelatedStandard.setKbi(kbi)
      shiftRelatedStandard.earliestWorkStartTime = earliestTime
      shiftRelatedStandard.latestWorkEndTime = latestTime

      return shiftRelatedStandard
   }

   static RecurringTaskStandard buildRecurringTaskStandard(
      assignment,
      kbi,
      standardSet,
      occurrenceType,
      frequencyType,
      dailyInterval,
      durationType,
      fixedHours) {
      def recurringTaskStandard = new RecurringTaskStandard()
      recurringTaskStandard.setAssignment(assignment)
      recurringTaskStandard.setStandardSet(standardSet)
      recurringTaskStandard.setKbi(kbi)
      recurringTaskStandard.setName("Task 1")
      recurringTaskStandard.setInitialDate(LocalDate.of(2000, 1, 1))
      recurringTaskStandard.setOccursDuringShift(assignment.getShifts().get(0))
      recurringTaskStandard.setOccurrenceType(occurrenceType)
      recurringTaskStandard.setFrequencyType(frequencyType)
      recurringTaskStandard.setDailyInterval(dailyInterval)
      recurringTaskStandard.setDurationType(durationType)
      recurringTaskStandard.setFixedHours(fixedHours)

      return recurringTaskStandard
   }

   static FlowPlan buildFlowPlan(property, startDateTime, endDateTime, flowPattern, percentToApply, currentSession) {
      1.upto(48) {
         flowPattern.getFlowPatternPeriod().add(new FlowPatternPeriod(flowPattern: flowPattern, periodNo: it, patternValue: percentToApply))
      }
      currentSession.save(flowPattern)
      def flowPlan = new FlowPlan(property: property, name: "Test Flow Plan", code: "test code",)
      flowPlan.monFlowPattern = flowPattern
      flowPlan.startDate = startDateTime
      flowPlan.endDate = endDateTime
      flowPlan.property = property
      return flowPlan
   }

   void verifyShiftInResults(plannedShifts, startDateTime, endDateTime, expectedCount) {
      def results = plannedShifts.findAll { it.startDateTime == startDateTime && it.endDateTime == endDateTime }
      assert results.size() == expectedCount

   }

   void verifyWorkContentInResults(workContentList, startDateTime, endDateTime, calculatedHours, expectedCount) {
      def results = workContentList.findAll {
         it.calculatedStartDateTime == startDateTime &&
         it.calculatedEndDateTime == endDateTime &&
         it.calculatedHours == calculatedHours
      }
      assert results.size() == expectedCount

   }

}
