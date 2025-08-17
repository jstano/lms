package com.stano.planner.engine.main.loader.laborstructure

import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.AssignmentPlannerSettings
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.ShiftRelatedStandard
import spock.lang.Specification

public class LaborStructureTest extends Specification {

   static a1 = new Assignment(id: 101)
   static a2 = new Assignment(id: 102)
   static ss1 = new StandardSet(id: 501)
   static ss2 = new StandardSet(id: 502)
   static ss3 = new StandardSet(id: 503)
   static aps1 = new AssignmentPlannerSettings(id: 1001,)
   static aps2 = new AssignmentPlannerSettings(id: 1002)
   static aps3 = new AssignmentPlannerSettings(id: 1003)
   static aps4 = new AssignmentPlannerSettings(id: 1004)
   static aps5 = new AssignmentPlannerSettings(id: 1005)
   static aps6 = new AssignmentPlannerSettings(id: 1006)
   static srs1 = new ShiftRelatedStandard(id: 2001)
   static srs2 = new ShiftRelatedStandard(id: 2002)
   static srs3 = new ShiftRelatedStandard(id: 2003)
   static as1 = new AssignmentShift(id: 3001)
   static as2 = new AssignmentShift(id: 3002)
   static as3 = new AssignmentShift(id: 3003)

   def testGetJobs() {

      List jobs = [a1]
      def laborStructure = new LaborStructure(jobs, new HashMap<Integer, PlannerSettings>(), [] as Map, [] as Map)

      expect:
      laborStructure.jobs == jobs
   }

   def testGetJobIds() {

      List jobs = [a1]
      def laborStructure = new LaborStructure(jobs, new HashMap<Integer, PlannerSettings>(), [] as Map, [] as Map)

      when:
      def jobIds = laborStructure.jobIds

      then:
      jobIds.size() == 1
      jobIds[0] == 101
   }

   def "if shiftRelatedStandards does not contain the assignment or standard set then getShiftRelatedStandards should return an empty list"() {

      def laborStructure = new LaborStructure([] as List, [] as Map, [(a1): [(ss1): []]] as Map, [] as Map)

      expect:
      laborStructure.getShiftRelatedStandards(a2, ss1).isEmpty()
      laborStructure.getShiftRelatedStandards(a1, ss2).isEmpty()
   }

   def "if shiftRelatedStandards does contain the assignment and standard set then getShiftRelatedStandards should return the list of standards"() {

      def laborStructure = new LaborStructure([] as List, [] as Map, [(a1): [(ss1): [srs1], (ss2): [srs2]],
                                                                      (a2): [(ss1): [srs3], (ss2): []]] as Map, [] as Map)

      expect:
      laborStructure.getShiftRelatedStandards(assignment, standardSet) == expectedResult

      where:
      assignment | standardSet | expectedResult
      a1         | ss1         | [srs1]
      a1         | ss2         | [srs2]
      a2         | ss1         | [srs3]
      a2         | ss2         | Collections.emptyList()
   }

   def "getShifts should work as expected"() {

      def department = new Assignment()
      def job = new Assignment(parentAssignment: department)
      def assignmentWithShifts = new Assignment(parentAssignment: job)
      def assignmentWithEmptyShifts = new Assignment(parentAssignment: job)
      def assignmentWithoutShifts = new Assignment(parentAssignment: job)
      def jobShifts = [(ss1): [as1], (ss2): [as2]]
      def assignmentShifts = [(ss2): [as3]]
      def emptyShifts = [:]

      def shiftMap = [(department): (emptyShifts),
                      (job): (jobShifts),
                      (assignmentWithShifts): (assignmentShifts),
                      (assignmentWithEmptyShifts): (emptyShifts)]

      def laborStructure = new LaborStructure([job] as List, [] as Map, [] as Map, shiftMap)

      expect:
      laborStructure.getShifts(department, ss1) == Collections.emptyList()
      laborStructure.getShifts(department, ss2) == Collections.emptyList()
      laborStructure.getShifts(department, ss3) == Collections.emptyList()
      laborStructure.getShifts(job, ss1) == jobShifts.get(ss1)
      laborStructure.getShifts(job, ss2) == jobShifts.get(ss2)
      laborStructure.getShifts(job, ss3) == Collections.emptyList()
      laborStructure.getShifts(assignmentWithShifts, ss1) == jobShifts.get(ss1)
      laborStructure.getShifts(assignmentWithShifts, ss2) == assignmentShifts.get(ss2)
      laborStructure.getShifts(assignmentWithShifts, ss3) == Collections.emptyList()
      laborStructure.getShifts(assignmentWithEmptyShifts, ss1) == jobShifts.get(ss1)
      laborStructure.getShifts(assignmentWithEmptyShifts, ss2) == jobShifts.get(ss2)
      laborStructure.getShifts(assignmentWithoutShifts, ss1) == jobShifts.get(ss1)
      laborStructure.getShifts(assignmentWithoutShifts, ss2) == jobShifts.get(ss2)

   }

   def "should get the correct Assignment Planner Settings for the assignment and  standard set "() {


      def laborStructure = new LaborStructure([],
                                              [(a1.getID()): [(ss1.getID()): aps1, (ss2.getID()): aps2, (ss3.getID()): aps3],
                                               (a2.getID()): [(ss1.getID()): aps4, (ss2.getID()): aps5, (ss3.getID()): aps6]],
                                              [:],
                                              [:])

      expect:
      expectedResult == laborStructure.getAssignmentPlannerSettings(assignment, standardSet)

      where:
      assignment | standardSet | expectedResult
      a1         | ss1         | aps1
      a1         | ss2         | aps2
      a1         | ss3         | aps3
      a2         | ss1         | aps4
      a2         | ss2         | aps5
      a2         | ss3         | aps6
   }

   def "should return null if the assignment or standard set do not exist in the Assignment Planner Settings"() {


      def laborStructure = new LaborStructure([],
                                              [(a2.getID()): [(ss1.getID()): aps4, (ss3.getID()): aps6]],
                                              [:],
                                              [:])

      expect:
      null == laborStructure.getAssignmentPlannerSettings(a1, ss1)
      null == laborStructure.getAssignmentPlannerSettings(a2, ss2)
   }
}
