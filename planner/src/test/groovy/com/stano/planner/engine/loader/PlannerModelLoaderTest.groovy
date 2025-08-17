package com.stano.planner.engine.loader

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.repositories.AssignmentDAO
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.LaborLevel
import spock.lang.Specification

public class PlannerModelLoaderTest extends Specification {

   def testLoad() {
      def assignments = [new Assignment(name: "SavedAssignment1", ID: 1, level: new LaborLevel(job: true)),
                         new Assignment(name: "SavedAssignment2", ID: 2, level: new LaborLevel(job: false)),
                         new Assignment(name: "SavedAssignment2", ID: 2, level: new LaborLevel(job: true))]


      def plannerModel = new PlannerModel()
      def laborStructure = Mock(LaborStructure)
      def assignmentDao = Mock(AssignmentDAO)
      assignmentDao.findAssignmentsFromJobIDs(_) >> assignments

      when:
      def jobs = assignmentDao.findAssignmentsFromJobIDs([_])

      then:
      plannerModel.setLaborStructure(laborStructure)

      then:
      jobs.size() == 3
   }
}
