package com.stano.planner.engine.main.loader.laborstructure

import com.stano.planner.engine.main.GenerateLaborDTO
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.InheritedPlannerSettings
import com.stano.planner.engine.entities.ShiftRelatedStandard
import com.stano.planner.engine.main.services.InheritedPlannerSettingsService
import spock.lang.Specification

public class LaborStructureLoaderTest extends Specification {

   def generateLaborDTO = new GenerateLaborDTO()
   def standardSet1 = new StandardSet(id: 1, name: 'SS1')
   def standardSet2 = new StandardSet(id: 2, name: 'SS2')
   def plannerModel = new PlannerModel()
   def job1 = new Assignment(ID: 200, name: 'job b')
   def job2 = new Assignment(ID: 201, name: 'job a')
   def assignment1 = new Assignment(ID: 202, name: 'assignment1 for Job 1')
   def assignment2 = new Assignment(ID: 203, name: 'assignment2 for Job 1')
   def assignment3 = new Assignment(ID: 204, name: 'assignment3 for Assignment 2')
   def jobLoader = Mock(JobLoader)
   def shiftRelatedStandardsLoader = Mock(ShiftRelatedStandardsLoader)
   def assignmentShiftLoader = Mock(AssignmentShiftLoader)
   def inheritedPlannerService = Mock(InheritedPlannerSettingsService)
   def plannerSettingsJ1SS1 = new InheritedPlannerSettings()
   def plannerSettingsJ1SS2 = new InheritedPlannerSettings()
   def plannerSettingsJ2SS1 = new InheritedPlannerSettings()
   def plannerSettingsJ2SS2 = new InheritedPlannerSettings()
   def plannerSettingsA1SS1 = new InheritedPlannerSettings()
   def plannerSettingsA1SS2 = new InheritedPlannerSettings()
   def plannerSettingsA2SS1 = new InheritedPlannerSettings()
   def plannerSettingsA2SS2 = new InheritedPlannerSettings()
   def plannerSettingsA3SS1 = new InheritedPlannerSettings()
   def plannerSettingsA3SS2 = new InheritedPlannerSettings()

   def srsJ1SS1 = new ShiftRelatedStandard(assignment: job1, standardSet: standardSet1)
   def srsJ1SS2_1 = new ShiftRelatedStandard(assignment: job1, standardSet: standardSet2)
   def srsJ1SS2_2 = new ShiftRelatedStandard(assignment: job1, standardSet: standardSet2)
   def srsJ2SS1 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet1)
   def srsJ2SS2_1 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet2)
   def srsJ2SS2_2 = new ShiftRelatedStandard(assignment: job2, standardSet: standardSet2)
   def srsA2SS2 = new ShiftRelatedStandard(assignment: assignment2, standardSet: standardSet2)

   def asJ1SS1_1 = new AssignmentShift(assignment: job1, standardSet: standardSet1)
   def asJ1SS1_2 = new AssignmentShift(assignment: job1, standardSet: standardSet1)
   def asJ1SS1_3 = new AssignmentShift(assignment: job1, standardSet: standardSet1)
   def asJ1SS2 = new AssignmentShift(assignment: job1, standardSet: standardSet2)
   def asJ2SS1 = new AssignmentShift(assignment: job2, standardSet: standardSet1)
   def asJ2SS2_1 = new AssignmentShift(assignment: job2, standardSet: standardSet2)
   def asJ2SS2_2 = new AssignmentShift(assignment: job2, standardSet: standardSet2)
   def asA1SS1 = new AssignmentShift(assignment: assignment1, standardSet: standardSet1)

   def laborStructureLoader = new LaborStructureLoader()

   def setup() {

      job1.assignments = [assignment1, assignment2]
      assignment2.assignments = [assignment3]
      assignment1.parentAssignment = job1
      assignment2.parentAssignment = job1
      assignment3.parentAssignment = assignment2

      plannerModel.launchedFromEventLabor = false
      jobLoader.loadJobs(generateLaborDTO, _) >> [job1, job2]

      assignmentShiftLoader.load(*_) >> { args ->
         assert args.size() == 2
         assert args[0].containsAll([job1.ID, job2.ID])
         assert args[1].containsAll([standardSet1.ID]) || args[1].containsAll([standardSet1.ID, standardSet2.ID])
         return args[1].size() == 1 ? [(job1): [(standardSet1): [asJ1SS1_1, asJ1SS1_2, asJ1SS1_3]],
                                       (job2): [(standardSet1): [asJ2SS1]],
                                       (assignment1): [(standardSet1) : [asA1SS1]]] :
                [(job1): [(standardSet1): [asJ1SS1_1, asJ1SS1_2, asJ1SS1_3], (standardSet2) : [asJ1SS2]],
                 (job2): [(standardSet1): [asJ2SS1], (standardSet2) : [asJ2SS2_1, asJ2SS2_2]],
                 (assignment1): [(standardSet1) : [asA1SS1]]]
      }

      shiftRelatedStandardsLoader.load(*_) >> { args ->
         assert args.size() == 2
         assert args[0].containsAll([job1.ID, job2.ID])
         assert args[1].containsAll([standardSet1.ID]) || args[1].containsAll([standardSet1.ID, standardSet2.ID])
         return args[1].size() == 1 ? [(job1): [(standardSet1): [srsJ1SS1]],
                                       (job2): [(standardSet1): [srsJ2SS1]]] :
                [(job1): [(standardSet1): [srsJ1SS1], (standardSet2): [srsJ1SS2_1, srsJ1SS2_2]],
                 (job2): [(standardSet1): [srsJ2SS1], (standardSet2): [srsJ2SS2_1, srsJ2SS2_2]],
                 (assignment2): [(standardSet2): [srsA2SS2]]]
      }

      inheritedPlannerService.getSettingsIncludingStartingNode(job1, standardSet1) >> plannerSettingsJ1SS1
      inheritedPlannerService.getSettingsIncludingStartingNode(job1, standardSet2) >> plannerSettingsJ1SS2
      inheritedPlannerService.getSettingsIncludingStartingNode(job2, standardSet1) >> plannerSettingsJ2SS1
      inheritedPlannerService.getSettingsIncludingStartingNode(job2, standardSet2) >> plannerSettingsJ2SS2
      inheritedPlannerService.getSettingsIncludingStartingNode(assignment1, standardSet1) >> plannerSettingsA1SS1
      inheritedPlannerService.getSettingsIncludingStartingNode(assignment1, standardSet2) >> plannerSettingsA1SS2
      inheritedPlannerService.getSettingsIncludingStartingNode(assignment2, standardSet1) >> plannerSettingsA2SS1
      inheritedPlannerService.getSettingsIncludingStartingNode(assignment2, standardSet2) >> plannerSettingsA2SS2
      inheritedPlannerService.getSettingsIncludingStartingNode(assignment3, standardSet1) >> plannerSettingsA3SS1
      inheritedPlannerService.getSettingsIncludingStartingNode(assignment3, standardSet2) >> plannerSettingsA3SS2

      laborStructureLoader.jobLoader = jobLoader
      laborStructureLoader.inheritedPlannerSettingsService = inheritedPlannerService
      laborStructureLoader.assignmentShiftLoader = assignmentShiftLoader
      laborStructureLoader.shiftRelatedStandardsLoader = shiftRelatedStandardsLoader
   }

   void 'test Load for non dynamic standard sets'() {

      plannerModel.setStandardSet(standardSet1)
      plannerModel.setStandardSetOnHighestDynamicRange(null)
      plannerModel.setDynamicStandardSets([])
      plannerModel.setDynamicStandardSetsMode(false)

      when:
      laborStructureLoader.load(generateLaborDTO, plannerModel)

      then:
      plannerModel.getLaborStructure().jobs.size() == 2
      plannerModel.getLaborStructure().jobs[0].ID == 201
      plannerModel.getLaborStructure().jobs[1].ID == 200
      plannerModel.getStandardSet() == standardSet1

      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job1, standardSet1) == plannerSettingsJ1SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job1, standardSet2) == null
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job2, standardSet1) == plannerSettingsJ2SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job2, standardSet2) == null
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment1, standardSet1) == plannerSettingsA1SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment1, standardSet2) == null
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment2, standardSet1) == plannerSettingsA2SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment2, standardSet2) == null
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment3, standardSet1) == plannerSettingsA3SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment3, standardSet2) == null

      plannerModel.getLaborStructure().getShiftRelatedStandards(job1, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShiftRelatedStandards(job1, standardSet1).containsAll([srsJ1SS1])
      plannerModel.getLaborStructure().getShiftRelatedStandards(job1, standardSet2) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(job2, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShiftRelatedStandards(job2, standardSet1).containsAll([srsJ2SS1])
      plannerModel.getLaborStructure().getShiftRelatedStandards(job2, standardSet2) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment1, standardSet1) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment1, standardSet2) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment2, standardSet1) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment2, standardSet2) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment2, standardSet2) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment3, standardSet1) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment3, standardSet2) == []

      plannerModel.getLaborStructure().getShifts(job1, standardSet1).size() == 3
      plannerModel.getLaborStructure().getShifts(job1, standardSet1).containsAll([asJ1SS1_1, asJ1SS1_2, asJ1SS1_3])
      plannerModel.getLaborStructure().getShifts(job1, standardSet2) == []
      plannerModel.getLaborStructure().getShifts(job2, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShifts(job2, standardSet1).containsAll([asJ2SS1])
      plannerModel.getLaborStructure().getShifts(job2, standardSet2) == []
      plannerModel.getLaborStructure().getShifts(assignment1, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShifts(assignment1, standardSet1) == [asA1SS1]
      plannerModel.getLaborStructure().getShifts(assignment1, standardSet2) == []
      plannerModel.getLaborStructure().getShifts(assignment2, standardSet1).size() == 3
      plannerModel.getLaborStructure().getShifts(assignment2, standardSet1).containsAll([asJ1SS1_1, asJ1SS1_2, asJ1SS1_3])
      plannerModel.getLaborStructure().getShifts(assignment2, standardSet2) == []
      plannerModel.getLaborStructure().getShifts(assignment3, standardSet1).size() == 3
      plannerModel.getLaborStructure().getShifts(assignment3, standardSet1).containsAll([asJ1SS1_1, asJ1SS1_2, asJ1SS1_3])
      plannerModel.getLaborStructure().getShifts(assignment3, standardSet2) == []
   }

   void 'test Load for dynamic standard sets'() {

      plannerModel.setStandardSet(null)
      plannerModel.setStandardSetOnHighestDynamicRange(standardSet2)
      plannerModel.setDynamicStandardSets([standardSet1, standardSet2])
      plannerModel.setDynamicStandardSetsMode(true)

      when:
      laborStructureLoader.load(generateLaborDTO, plannerModel)

      then:
      plannerModel.getLaborStructure().jobs.size() == 2
      plannerModel.getLaborStructure().jobs[0].ID == 201
      plannerModel.getLaborStructure().jobs[1].ID == 200
      plannerModel.getStandardSet() == standardSet2

      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job1, standardSet1) == plannerSettingsJ1SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job1, standardSet2) == plannerSettingsJ1SS2
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job2, standardSet1) == plannerSettingsJ2SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(job2, standardSet2) == plannerSettingsJ2SS2
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment1, standardSet1) == plannerSettingsA1SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment1, standardSet2) == plannerSettingsA1SS2
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment2, standardSet1) == plannerSettingsA2SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment2, standardSet2) == plannerSettingsA2SS2
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment3, standardSet1) == plannerSettingsA3SS1
      plannerModel.getLaborStructure().getAssignmentPlannerSettings(assignment3, standardSet2) == plannerSettingsA3SS2


      plannerModel.getLaborStructure().getShiftRelatedStandards(job1, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShiftRelatedStandards(job1, standardSet1).containsAll([srsJ1SS1])
      plannerModel.getLaborStructure().getShiftRelatedStandards(job1, standardSet2).size() == 2
      plannerModel.getLaborStructure().getShiftRelatedStandards(job1, standardSet2).containsAll([srsJ1SS2_1, srsJ1SS2_2])
      plannerModel.getLaborStructure().getShiftRelatedStandards(job2, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShiftRelatedStandards(job2, standardSet1).containsAll([srsJ2SS1])
      plannerModel.getLaborStructure().getShiftRelatedStandards(job2, standardSet2).size() == 2
      plannerModel.getLaborStructure().getShiftRelatedStandards(job2, standardSet2).containsAll([srsJ2SS2_1, srsJ2SS2_2])
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment1, standardSet1) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment1, standardSet2) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment2, standardSet1) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment2, standardSet2).size() == 1
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment2, standardSet2).containsAll([srsA2SS2])
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment3, standardSet1) == []
      plannerModel.getLaborStructure().getShiftRelatedStandards(assignment3, standardSet2) == []

      plannerModel.getLaborStructure().getShifts(job1, standardSet1).size() == 3
      plannerModel.getLaborStructure().getShifts(job1, standardSet1).containsAll([asJ1SS1_1, asJ1SS1_2, asJ1SS1_3])
      plannerModel.getLaborStructure().getShifts(job1, standardSet2).size() == 1
      plannerModel.getLaborStructure().getShifts(job1, standardSet2).containsAll([asJ1SS2])
      plannerModel.getLaborStructure().getShifts(job2, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShifts(job2, standardSet1).containsAll([asJ2SS1])
      plannerModel.getLaborStructure().getShifts(job2, standardSet2).size() == 2
      plannerModel.getLaborStructure().getShifts(job2, standardSet2).containsAll([asJ2SS2_1, asJ2SS2_2])
      plannerModel.getLaborStructure().getShifts(assignment1, standardSet1).size() == 1
      plannerModel.getLaborStructure().getShifts(assignment1, standardSet1) == [asA1SS1]
      plannerModel.getLaborStructure().getShifts(assignment1, standardSet2).size() == 1
      plannerModel.getLaborStructure().getShifts(assignment1, standardSet2).containsAll([asJ1SS2])
      plannerModel.getLaborStructure().getShifts(assignment2, standardSet1).size() == 3
      plannerModel.getLaborStructure().getShifts(assignment2, standardSet1).containsAll([asJ1SS1_1, asJ1SS1_2, asJ1SS1_3])
      plannerModel.getLaborStructure().getShifts(assignment2, standardSet2).size() == 1
      plannerModel.getLaborStructure().getShifts(assignment2, standardSet2).containsAll([asJ1SS2])
      plannerModel.getLaborStructure().getShifts(assignment3, standardSet1).size() == 3
      plannerModel.getLaborStructure().getShifts(assignment3, standardSet1).containsAll([asJ1SS1_1, asJ1SS1_2, asJ1SS1_3])
      plannerModel.getLaborStructure().getShifts(assignment3, standardSet2).size() == 1
      plannerModel.getLaborStructure().getShifts(assignment3, standardSet2).containsAll([asJ1SS2])
   }
}
