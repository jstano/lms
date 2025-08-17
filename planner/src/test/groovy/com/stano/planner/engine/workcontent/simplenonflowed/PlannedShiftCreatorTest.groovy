package com.stano.planner.engine.workcontent.simplenonflowed

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.ShiftCategory
import com.stano.planner.engine.entities.WorkContent
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

public class PlannedShiftCreatorTest extends Specification {

   void testCreatePlannedShiftsFromWorkContentsEmptyWorkContentList() {
      def plannedShiftCreator = new PlannedShiftCreator()

      when:
      def plannedShifts = plannedShiftCreator.createPlannedShiftsFromWorkContents([])

      then:
      plannedShifts.isEmpty()
   }

   void testCreatePlannedShiftsFromWorkContents() {
      def date1 = LocalDate.of(2013, 1, 1)
      def date2 = LocalDate.of(2013, 1, 2)
      def startDateTime1 = date1.toLocalDateTime(LocalTime.of(8, 0))
      def endDateTime1 = date1.toLocalDateTime(LocalTime.of(16, 0))
      def startDateTime2 = date1.toLocalDateTime(LocalTime.of(7, 0))
      def endDateTime2 = date1.toLocalDateTime(LocalTime.of(17, 0))

      def job1 = new Assignment(property: new Property(defaultShiftCategory: new ShiftCategory()))
      def job2 = new Assignment(property: new Property(defaultShiftCategory: new ShiftCategory()))
      def assignment = Mock(Assignment)

      def workContent1 = new WorkContent(job: job1, shiftType: PlanType.FORECAST, shiftDate: date1,
                                         calculatedStartDateTime: startDateTime1, calculatedEndDateTime: endDateTime1,
                                         calculatedHours: 8.0, assignment: assignment)

      def workContent2 = new WorkContent(job: job2, shiftType: PlanType.ORIGINAL, shiftDate: date2,
                                         calculatedStartDateTime: startDateTime2, calculatedEndDateTime: endDateTime2,
                                         calculatedHours: 10.0)

      def plannedShiftCreator = new PlannedShiftCreator()

      when:
      def plannedShifts = plannedShiftCreator.createPlannedShiftsFromWorkContents([workContent1, workContent2])

      then:
      plannedShifts.size() == 2
      verifyPlannedShiftsHaveCorrectPlanTypesAndWorkContentInformation(workContent1, workContent2, plannedShifts)
   }

   void verifyPlannedShiftsHaveCorrectPlanTypesAndWorkContentInformation(workContent1, workContent2, plannedShifts) {
      def workContent1Shifts = plannedShifts.findAll { it.job == workContent1.job }
      def workContent2Shifts = plannedShifts.findAll { it.job == workContent2.job }

      assert workContent1Shifts.size() == 1
      assert workContent2Shifts.size() == 1

      assert workContent1Shifts[0].shiftDate == workContent1.shiftDate
      assert workContent1Shifts[0].dateShiftGeneratedFrom == workContent1.shiftDate
      assert workContent1Shifts[0].startDateTime == workContent1.calculatedStartDateTime
      assert workContent1Shifts[0].endDateTime == workContent1.calculatedEndDateTime
      assert workContent1Shifts[0].duration == workContent1.calculatedHours
      assert workContent1Shifts[0].assignment == workContent1.assignment

      assert workContent2Shifts[0].shiftDate == workContent2.shiftDate
      assert workContent2Shifts[0].dateShiftGeneratedFrom == workContent2.shiftDate
      assert workContent2Shifts[0].startDateTime == workContent2.calculatedStartDateTime
      assert workContent2Shifts[0].endDateTime == workContent2.calculatedEndDateTime
      assert workContent2Shifts[0].duration == workContent2.calculatedHours
      assert workContent2Shifts[0].assignment == workContent2.assignment
   }
}
