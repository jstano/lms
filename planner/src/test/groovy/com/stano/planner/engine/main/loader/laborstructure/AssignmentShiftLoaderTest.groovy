package com.stano.planner.engine.main.loader.laborstructure


import com.stano.planner.engine.repositories.AssignmentShiftDAO
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.StandardSet
import spock.lang.Specification

class AssignmentShiftLoaderTest extends Specification {

   def standardSet1 = new StandardSet(id: 1, name: "ss1")
   def standardSet2 = new StandardSet(id: 2, name: "ss2")
   def job1 = new Assignment(ID: 200, name: 'job b')
   def job2 = new Assignment(ID: 201, name: 'job a')

   def asJ1SS1_1 = new AssignmentShift(assignment: job1, standardSet: standardSet1)
   def asJ1SS1_2 = new AssignmentShift(assignment: job1, standardSet: standardSet1)
   def asJ1SS1_3 = new AssignmentShift(assignment: job1, standardSet: standardSet1)
   def asJ1SS2 = new AssignmentShift(assignment: job1, standardSet: standardSet2)
   def asJ2SS1 = new AssignmentShift(assignment: job2, standardSet: standardSet1)
   def asJ2SS2_1 = new AssignmentShift(assignment: job2, standardSet: standardSet2)
   def asJ2SS2_2 = new AssignmentShift(assignment: job2, standardSet: standardSet2)

   def assignmentShiftDAO = Mock(AssignmentShiftDAO) {
      findByStandardSetIdsAndAssignmentIds(*_) >> {args ->
         assert args.size() == 2
         assert args[0].containsAll([standardSet1.ID, standardSet2.ID])
         assert args[1].containsAll([job1.ID, job2.ID])
         return [asJ1SS1_1, asJ1SS1_2, asJ1SS1_3, asJ1SS2, asJ2SS1, asJ2SS2_1, asJ2SS2_2]
      }
   }

   def "returns the correct map for the given parameters"() {
      def loader = new AssignmentShiftLoader()
      loader.assignmentShiftDAO = assignmentShiftDAO

      when:
      def result = loader.load([job1.ID, job2.ID], [standardSet1.ID, standardSet2.ID])

      then:
      result.size() == 2
      result.get(job1).size() == 2
      result.get(job1).get(standardSet1).size() == 3
      result.get(job1).get(standardSet1).containsAll([asJ1SS1_1, asJ1SS1_2, asJ1SS1_3])
      result.get(job1).get(standardSet2).size() == 1
      result.get(job1).get(standardSet2).containsAll([asJ1SS2])
      result.get(job2).get(standardSet1).size() == 1
      result.get(job2).get(standardSet1).containsAll([asJ2SS1])
      result.get(job2).get(standardSet2).size() == 2
      result.get(job2).get(standardSet2).containsAll([asJ2SS2_1, asJ2SS2_2])
   }
}
