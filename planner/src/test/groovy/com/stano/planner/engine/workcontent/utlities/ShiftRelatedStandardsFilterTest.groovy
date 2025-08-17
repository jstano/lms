package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import spock.lang.Specification

import java.time.LocalDate

public class ShiftRelatedStandardsFilterTest extends Specification {

   def "filter"() {
      def assignment = new Assignment()
      def standardSet1 = new StandardSet(ID: 1);
      def shift1 = new AssignmentShift(ID: 1)
      def shift2 = new AssignmentShift(ID: 2)
      def shiftDate = LocalDate.of()
      def assignmentShiftDetail = Mock(AssignmentShiftDetail)
      assignmentShiftDetail.getAssignmentShift() >> shift1

      def shiftRelatedStandard1 = new ShiftRelatedStandard(standardSet: standardSet1, assignmentShift: shift1, workType: WorkType.DAILY)
      def shiftRelatedStandard2 = new ShiftRelatedStandard(standardSet: standardSet1, assignmentShift: shift2, workType: WorkType.DAILY)
      def shiftRelatedStandard3 = new ShiftRelatedStandard(standardSet: standardSet1, assignmentShift: shift1, workType: WorkType.STAFF)
      def shiftRelatedStandards = [shiftRelatedStandard1, shiftRelatedStandard2, shiftRelatedStandard3]

      def laborStructure = Mock(LaborStructure)
      laborStructure.getShiftRelatedStandards(assignment, standardSet1) >> shiftRelatedStandards

      def plannerModel = new PlannerModel(standardSet: standardSet1, laborStructure: laborStructure)

      def plannerSettings = Mock(PlannerSettings)
      def shiftRelatedStandardsFilter = new ShiftRelatedStandardsFilter();
      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, shiftDate, assignmentShiftDetail)

      when:
      def result = shiftRelatedStandardsFilter.filterStandardsForNonStaff(generatorParameters)

      then:
      result.size() == 1
      result.get(0) == shiftRelatedStandard1
   }
}
