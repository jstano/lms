package com.stano.planner.engine.main.model;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.StandardSet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LaborStructure {

   private final List<Assignment> jobs;
   private final Map<Integer, Map<Integer, PlannerSettings>> inheritedPlannerSettingsMap;
   private final Map<Assignment, Map<StandardSet, List<ShiftRelatedStandard>>> shiftRelatedStandardsMap;
   private final Map<Assignment, Map<StandardSet, List<AssignmentShift>>> shiftsMap;

   public LaborStructure(List<Assignment> jobs,
                         Map<Integer, Map<Integer, PlannerSettings>> inheritedPlannerSettingsMap,
                         Map<Assignment, Map<StandardSet, List<ShiftRelatedStandard>>> shiftRelatedStandardsMap,
                         Map<Assignment, Map<StandardSet, List<AssignmentShift>>> shiftsMap) {

      this.jobs = jobs;
      this.inheritedPlannerSettingsMap = inheritedPlannerSettingsMap;
      this.shiftRelatedStandardsMap = shiftRelatedStandardsMap;
      this.shiftsMap = shiftsMap;
   }

   public List<Assignment> getJobs() {

      return jobs;
   }

   public Collection<Integer> getJobIds() {

      Set<Integer> jobIds = new HashSet<Integer>(jobs.size());

      for (Assignment job : jobs) {
         jobIds.add(job.getId());
      }

      return jobIds;
   }

   public List<Assignment> getNonEventRelatedJobs(StandardSet standardSet) {
      return jobs;
   }

   public List<ShiftRelatedStandard> getShiftRelatedStandards(Assignment assignment, StandardSet standardSet) {

      return shiftRelatedStandardsMap.getOrDefault(assignment, new HashMap<>())
                                     .getOrDefault(standardSet, new ArrayList<>());
   }

   public List<AssignmentShift> getShifts(Assignment assignment, StandardSet standardSet) {

      List<AssignmentShift> shifts = shiftsMap.getOrDefault(assignment, new HashMap<>())
                                              .getOrDefault(standardSet, new ArrayList<>());

      if (shifts == null || shifts.isEmpty()) {
         if (assignment.getParentAssignment() != null) {
            return getShifts(assignment.getParentAssignment(), standardSet);
         }
         return Collections.emptyList();
      }
      return shifts;
   }

   public PlannerSettings getAssignmentPlannerSettings(Assignment assignment, StandardSet standardSet) {

      return inheritedPlannerSettingsMap.getOrDefault(assignment.getId(), new HashMap<>()).get(standardSet.getId());
   }
}
