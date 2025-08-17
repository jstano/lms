package com.stano.planner.engine.workcontent.simplenonflowed

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import spock.lang.Specification

import java.time.LocalDate

public class SimpleNonFlowedCalculationResultTest extends Specification {

   def "test bean "() {

      def numberOfFullTimeShifts = 0;
      def numberOfShortShifts =0;
      def job = Mock(Assignment )
      def assignmentShift = Mock(AssignmentShift )
      def effectiveJobDate = LocalDate.of()

      SimpleNonFlowedCalculationResult shiftRecordBean = new SimpleNonFlowedCalculationResult()
      shiftRecordBean.setShiftDate(effectiveJobDate)
      shiftRecordBean.setAssignmentShift(assignmentShift)
      shiftRecordBean.setJob(job)
      shiftRecordBean.setNumberOfFullTimeShifts(numberOfFullTimeShifts)
      shiftRecordBean.setRemainingWorkHours(numberOfShortShifts)
      shiftRecordBean.setWorkHoursToCoverBreaks(500.0)

      expect:
      shiftRecordBean.getAssignmentShift() == assignmentShift
      shiftRecordBean.getShiftDate() == effectiveJobDate
      shiftRecordBean.getJob() == job
      shiftRecordBean.getNumberOfFullTimeShifts() == numberOfFullTimeShifts
      shiftRecordBean.getRemainingWorkHours() == numberOfShortShifts
      shiftRecordBean.getWorkHoursToCoverBreaks() == 500.0
   }
}
