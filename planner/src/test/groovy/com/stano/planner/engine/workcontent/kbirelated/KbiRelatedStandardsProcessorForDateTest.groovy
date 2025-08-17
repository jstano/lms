package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalTime

public class KbiRelatedStandardsProcessorForDateTest extends Specification {

   void 'kbiRelatedStandardsProcessorForShift is only used with valid assignmentShiftDetails'() {

      def standardSet = new StandardSet(ID: 1001, name: "1001")
      def assignment = Mock(Assignment)

      def assignmentShift1 = new AssignmentShift(ID: 2001, shiftName: "2001", standardSet: standardSet)
      def assignmentShift2 = new AssignmentShift(ID: 2002, shiftName: "2002", standardSet: standardSet)
      def assignmentShift3 = new AssignmentShift(ID: 2003, shiftName: "2003", standardSet: standardSet)

      def laborStructure = Mock(LaborStructure)
      laborStructure.getShifts(assignment, standardSet) >> [assignmentShift1, assignmentShift2, assignmentShift3]

      def plannerModel = Mock(PlannerModel) {
         getStandardSet() >> standardSet
         getLaborStructure() >> laborStructure
      }
      def plannerSettings = Mock(PlannerSettings)
      def shiftDate = LocalDate.of(2013, 1, 1)
      def shiftTime = LocalTime.of()

      def assignmentShiftDetailService = Mock(AssignmentShiftDetailService)
      def kbiRelatedStandardsProcessorForShift = Mock(KbiRelatedStandardsProcessorForShift)

      def kbiRelatedStandardsProcessorForDate = new KbiRelatedStandardsProcessorForDate()
      kbiRelatedStandardsProcessorForDate.assignmentShiftDetailService = assignmentShiftDetailService
      kbiRelatedStandardsProcessorForDate.kbiRelatedStandardsProcessorForShift = kbiRelatedStandardsProcessorForShift

      def validAssignmentShiftDetail = new AssignmentShiftDetail(startTime: shiftTime, endTime: shiftTime)
      def nullAssignmentShiftDetail = null
      def invalidTimesAssignmentShiftDetail = new AssignmentShiftDetail()

      def generatorParametersMatcher1 = { it.plannerModel == plannerModel && it.assignment == assignment && it.shiftDate == shiftDate && it.assignmentShiftDetail == validAssignmentShiftDetail && it.plannerSettings == plannerSettings }
      def generatorParametersMatcher2 = { it.plannerModel == plannerModel && it.assignment == assignment && it.shiftDate == shiftDate && it.assignmentShiftDetail == nullAssignmentShiftDetail && it.plannerSettings == plannerSettings }
      def generatorParametersMatcher3 = { it.plannerModel == plannerModel && it.assignment == assignment && it.shiftDate == shiftDate && it.assignmentShiftDetail == invalidTimesAssignmentShiftDetail && it.plannerSettings == plannerSettings }

      assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, null, plannerModel, assignmentShift1) >> validAssignmentShiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, null, plannerModel, assignmentShift2) >> nullAssignmentShiftDetail
      assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, null, plannerModel, assignmentShift3) >> invalidTimesAssignmentShiftDetail

      when:
      kbiRelatedStandardsProcessorForDate.processStandardsForDate(assignment, plannerModel, plannerSettings, shiftDate, standardSet)

      then:
      1 * kbiRelatedStandardsProcessorForShift.processStandardsForShift({ generatorParametersMatcher1.curry(it)() });
      0 * kbiRelatedStandardsProcessorForShift.processStandardsForShift({ generatorParametersMatcher2.curry(it)() });
      0 * kbiRelatedStandardsProcessorForShift.processStandardsForShift({ generatorParametersMatcher3.curry(it)() });
   }
}
