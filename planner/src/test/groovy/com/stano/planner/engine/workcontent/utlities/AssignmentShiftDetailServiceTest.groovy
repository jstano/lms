package com.stano.planner.engine.workcontent.utlities

import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.EnvironmentData
import spock.lang.Specification

import java.time.LocalDate

public class AssignmentShiftDetailServiceTest extends Specification {

   void testGetAssignmentShiftDetailNoEnvironment() {

      def date = LocalDate.of(2013, 1, 1)
      def kbi = new KBI(ID: 100)
      def environment = new Environment(ID: 400, dayOfWeek: DayOfWeek.TUE)

      def assignmentShift = new AssignmentShift()
      assignmentShift.shiftDetails.add(new AssignmentShiftDetail(id: 500, environment: environment))

      def environments = new Environments([environment], [])
      environments.getEnvironmentForDate(date) >> environment

      def environmentData = Mock(EnvironmentData)
      environmentData.getEnvironmentForKBIAndDate(kbi, date) >> null

      def plannerModel = Mock(PlannerModel)
      plannerModel.getEnvironmentData() >> environmentData
      plannerModel.getEnvironments() >> environments

      def assignmentShiftDetailService = new AssignmentShiftDetailService()

      when:
      def assignmentShiftDetail = assignmentShiftDetailService.getAssignmentShiftDetail(date, kbi, plannerModel, assignmentShift)

      then:
      assignmentShiftDetail.id == 500
   }

   void testGetAssignmentShiftDetailWithEnvironmentButNoOverride() {

      def date = LocalDate.of(2013, 1, 1)
      def kbi = new KBI(ID: 100)
      def tueEnvironment = new Environment(ID: 400, dayOfWeek: DayOfWeek.TUE)
      def normalEnvironment = new Environment(ID: 401)

      def assignmentShift = new AssignmentShift()
      assignmentShift.shiftDetails.add(new AssignmentShiftDetail(id: 500, environment: tueEnvironment))

      def environments = new Environments([tueEnvironment], [normalEnvironment])
      environments.getEnvironmentForDate(date) >> tueEnvironment

      def environmentData = Mock(EnvironmentData)
      environmentData.getEnvironmentForKBIAndDate(kbi, date) >> normalEnvironment

      def plannerModel = Mock(PlannerModel)
      plannerModel.getEnvironmentData() >> environmentData
      plannerModel.getEnvironments() >> environments

      def assignmentShiftDetailService = new AssignmentShiftDetailService()

      when:
      def assignmentShiftDetail = assignmentShiftDetailService.getAssignmentShiftDetail(date, kbi, plannerModel, assignmentShift)

      then:
      assignmentShiftDetail.id == 500
   }

   void testGetAssignmentShiftDetailWithEnvironmentOverride() {

      def date = LocalDate.of(2013, 1, 1)
      def kbi = new KBI(ID: 100)
      def tueEnvironment = new Environment(ID: 400, dayOfWeek: DayOfWeek.TUE)
      def normalEnvironment = new Environment(ID: 401)

      def assignmentShift = new AssignmentShift()
      assignmentShift.shiftDetails.add(new AssignmentShiftDetail(id: 500, environment: tueEnvironment))
      assignmentShift.shiftDetails.add(new AssignmentShiftDetail(id: 501, environment: normalEnvironment))

      def environments = new Environments([tueEnvironment], [normalEnvironment])
      environments.getEnvironmentForDate(date) >> tueEnvironment

      def environmentData = Mock(EnvironmentData)
      environmentData.getEnvironmentForKBIAndDate(kbi, date) >> normalEnvironment

      def plannerModel = Mock(PlannerModel)
      plannerModel.getEnvironmentData() >> environmentData
      plannerModel.getEnvironments() >> environments

      def assignmentShiftDetailService = new AssignmentShiftDetailService()

      when:
      def assignmentShiftDetail = assignmentShiftDetailService.getAssignmentShiftDetail(date, kbi, plannerModel, assignmentShift)

      then:
      assignmentShiftDetail.id == 501
   }
}
