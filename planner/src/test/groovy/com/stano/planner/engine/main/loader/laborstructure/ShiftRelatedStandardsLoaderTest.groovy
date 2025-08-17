package com.stano.planner.engine.main.loader.laborstructure

import com.stano.planner.engine.repositories.ShiftRelatedStandardDAO
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.ShiftRelatedStandard
import spock.lang.Specification

class ShiftRelatedStandardsLoaderTest extends Specification {

   def standardSet1 = new StandardSet(id: 1, name: "ss1")
   def standardSet2 = new StandardSet(id: 2, name: "ss2")
   def job1 = new Assignment(ID: 200, name: 'job b')
   def job2 = new Assignment(ID: 201, name: 'job a')

   def srsJ1SS1 = new ShiftRelatedStandard(assignment: job1, standardSet: standardSet1)
   def srsJ1SS2_1 = new ShiftRelatedStandard(assignment: job1, standardSet: standardSet2)
   def srsJ1SS2_2 = new ShiftRelatedStandard(assignment: job1, standardSet: standardSet2)
   def srsJ2SS1_1 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet1)
   def srsJ2SS1_2 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet1)
   def srsJ2SS1_3 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet1)
   def srsJ2SS2_1 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet2)
   def srsJ2SS2_2 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet2)

   def shiftRelatedStandardDAO = Mock(ShiftRelatedStandardDAO) {
      findByStandardSetIdsAndAssignmentIds(*_) >> { args ->
         assert args.size() == 2
         assert args[0].containsAll([standardSet1.ID, standardSet2.ID])
         assert args[1].containsAll([job1.ID, job2.ID])
         return [srsJ1SS1, srsJ1SS2_1, srsJ2SS1_1, srsJ2SS1_2, srsJ2SS1_3, srsJ2SS2_1, srsJ2SS2_2, srsJ1SS2_2]
      }
   }

   def "returns the correct map for the given parameters "() {
      def loader = new ShiftRelatedStandardsLoader()
      loader.shiftRelatedStandardDAO = shiftRelatedStandardDAO

      when:
      def result = loader.load([job1.ID, job2.ID], [standardSet1.ID, standardSet2.ID])

      then:
      result.size() == 2
      result.get(job1).size() == 2
      result.get(job1).get(standardSet1).size() == 1
      result.get(job1).get(standardSet1).containsAll([srsJ1SS1])
      result.get(job1).get(standardSet2).size() == 2
      result.get(job1).get(standardSet2).containsAll([srsJ1SS2_1, srsJ1SS2_2])
      result.get(job2).get(standardSet1).size() == 3
      result.get(job2).get(standardSet1).containsAll([srsJ2SS1_1, srsJ2SS1_2, srsJ2SS1_3])
      result.get(job2).get(standardSet2).size() == 2
      result.get(job2).get(standardSet2).containsAll([srsJ2SS2_1, srsJ2SS2_2])
   }
}
