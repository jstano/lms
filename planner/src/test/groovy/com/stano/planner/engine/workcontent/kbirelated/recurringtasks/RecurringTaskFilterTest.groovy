package com.stano.planner.engine.workcontent.kbirelated.recurringtasks

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.FrequencyType
import com.stano.planner.engine.entities.OccurrenceType
import com.stano.planner.engine.entities.RecurringTaskStandard
import com.stano.planner.engine.entities.StandardSet
import spock.lang.Specification

import java.time.LocalDate

class RecurringTaskFilterTest extends Specification {

   def "should return the correct list of Recurring Standards when given an AssignmentShift and Date"() {

      given: "An Assignment"
      Assignment assignment = new Assignment()

      and: "two different standard Sets"
      StandardSet standardSet1 = new StandardSet(id: 5)
      StandardSet standardSet2 = new StandardSet(id: 6)

      and: "two shifts for standard set 1"
      AssignmentShift assignmentShift1 = new AssignmentShift(assignment: assignment, standardSet: standardSet1)
      AssignmentShift assignmentShift2 = new AssignmentShift(assignment: assignment, standardSet: standardSet1)

      and: "two shifts for standard set 2"
      AssignmentShift assignmentShift3 = new AssignmentShift(assignment: assignment, standardSet: standardSet2)
      AssignmentShift assignmentShift4 = new AssignmentShift(assignment: assignment, standardSet: standardSet2)

      assignment.shifts.addAll([assignmentShift1,assignmentShift2, assignmentShift3, assignmentShift4])

      and: "some recurring standards for different shifts and Daily occurrence types"
      RecurringTaskStandard standard_AS1_Daily = new RecurringTaskStandard(assignment: assignment, standardSet: standardSet1,
                                                                           initialDate: LocalDate.of(2015, 1,1),
                                                                           frequencyType: FrequencyType.DAILY, dailyInterval: 1,
                                                                           occurrenceType: OccurrenceType.DURING_SHIFT,
                                                                           occursDuringShift: assignmentShift1)

      RecurringTaskStandard standard_AS2_Daily = new RecurringTaskStandard(assignment: assignment, standardSet: standardSet1,
                                                                           initialDate: LocalDate.of(2015, 1,1),
                                                                           frequencyType: FrequencyType.DAILY, dailyInterval: 1,
                                                                           occurrenceType: OccurrenceType.DURING_SHIFT,
                                                                           occursDuringShift: assignmentShift2)

      RecurringTaskStandard standard_AS3_Daily = new RecurringTaskStandard(assignment: assignment, standardSet: standardSet2,
                                                                           initialDate: LocalDate.of(2015, 1,1),
                                                                           frequencyType: FrequencyType.DAILY, dailyInterval: 1,
                                                                           occurrenceType: OccurrenceType.DURING_SHIFT,
                                                                           occursDuringShift: assignmentShift3)

      RecurringTaskStandard standard_AS4_Daily = new RecurringTaskStandard(assignment: assignment, standardSet: standardSet2,
                                                                           initialDate: LocalDate.of(2015, 1,1),
                                                                           frequencyType: FrequencyType.DAILY, dailyInterval: 1,
                                                                           occurrenceType: OccurrenceType.DURING_SHIFT,
                                                                           occursDuringShift: assignmentShift4)

      assignment.recurringTaskStandards.addAll([standard_AS1_Daily, standard_AS2_Daily, standard_AS3_Daily, standard_AS4_Daily])

      when: "the filter is requested to provide the applicable Recurring Standards for the AssignmentShift, a Date and a StandardSet"
      def results = RecurringTaskFilter.filterForShiftAndDateAndStandardSet(assignmentShift2, LocalDate.of(2015, 1, 1), standardSet1.getID())

      then:
      results?.size() == 1
      results[0] == standard_AS2_Daily
   }


}
