package com.stano.planner.engine.workcontent.kbirelated


import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.WorkContent
import com.stano.planner.engine.entities.WorkContentLog
import spock.lang.Specification

public class KbiRelatedResultsTest extends Specification {

   void testFlowedResults() {

      def plannedShift1 = Mock(PlannedShift)
      def plannedShift2 = Mock(PlannedShift)
      def plannedShift3 = Mock(PlannedShift)
      def workContent1 = Mock(WorkContent)
      def workContent2 = Mock(WorkContent)

      def flowedResults = new KbiRelatedResults()

      flowedResults.plannedShifts.add(plannedShift1)
      flowedResults.plannedShifts.add(plannedShift2)
      flowedResults.plannedShifts.add(plannedShift3)
      flowedResults.workContents.add(workContent1)
      flowedResults.workContents.add(workContent2)

      expect:
      flowedResults.plannedShifts.size() == 3
      flowedResults.plannedShifts.contains(plannedShift1)
      flowedResults.plannedShifts.contains(plannedShift2)
      flowedResults.plannedShifts.contains(plannedShift3)

      flowedResults.workContents.size() == 2
      flowedResults.workContents.contains(workContent1)
      flowedResults.workContents.contains(workContent2)
   }

   void testClearFlowedResults() {

      def plannedShift1 = Mock(PlannedShift)
      def plannedShift2 = Mock(PlannedShift)
      def plannedShift3 = Mock(PlannedShift)
      def workContent1 = Mock(WorkContent)
      def workContent2 = Mock(WorkContent)
      def workContentLog1 = Mock(WorkContentLog)
      def workContentLog2 = Mock(WorkContentLog)

      def flowedResults = new KbiRelatedResults()

      flowedResults.plannedShifts.add(plannedShift1)
      flowedResults.plannedShifts.add(plannedShift2)
      flowedResults.plannedShifts.add(plannedShift3)
      flowedResults.workContents.add(workContent1)
      flowedResults.workContents.add(workContent2)
      flowedResults.workContentLogger.addWorkContentLog(workContentLog1)
      flowedResults.workContentLogger.addWorkContentLog(workContentLog2)

      when:
      flowedResults.clear()

      then:
      flowedResults.plannedShifts.isEmpty()
      flowedResults.workContents.isEmpty()
      flowedResults.workContentLogger.workContentLogList.isEmpty()
   }
}
