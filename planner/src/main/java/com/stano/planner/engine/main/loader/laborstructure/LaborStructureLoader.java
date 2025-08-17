package com.stano.planner.engine.main.loader.laborstructure;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.main.GenerateLaborDTO;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.LaborStructure;
import com.stano.planner.engine.main.services.InheritedPlannerSettingsService;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

@Component
public class LaborStructureLoader {

   @Autowired private JobLoader jobLoader;
   @Autowired private ShiftRelatedStandardsLoader shiftRelatedStandardsLoader;
   @Autowired private AssignmentShiftLoader assignmentShiftLoader;

   protected InheritedPlannerSettingsService inheritedPlannerSettingsService = new InheritedPlannerSettingsService();


   public void load(GenerateLaborDTO generatorParameters, PlannerModel plannerModel) {

      StandardSet fixedStandardSet = plannerModel.getStandardSet();
      List<StandardSet> standardSets = plannerModel.isDynamicStandardSetsMode() ? plannerModel.getDynamicStandardSets()
                                                                                : Arrays.asList(fixedStandardSet);

      List<Assignment> jobs = jobLoader.loadJobs(generatorParameters, fixedStandardSet);
      List<Assignment> assignments = loadAssignmentsForJobs(jobs);
      List<Integer> assignmentIds = assignments.stream().map(Assignment::getId).collect(toList());
      List<Integer> standardSetIds = standardSets.stream().map(StandardSet::getId).collect(toList());

      jobs.forEach(this::preloadAssignmentData);

      Collections.sort(jobs, Comparator.comparing(Assignment::getFullName));

      plannerModel.setLaborStructure(new LaborStructure(jobs,
                                                        loadPlannerSettings(assignments, standardSets),
                                                        shiftRelatedStandardsLoader.load(assignmentIds, standardSetIds),
                                                        assignmentShiftLoader.load(assignmentIds, standardSetIds)));
   }

   private List<Assignment> loadAssignmentsForJobs(List<Assignment> jobs) {

      Set<Assignment> assignments = new HashSet<>();

      jobs.forEach(job -> {
         Assignment parentAssignment = job.getParentAssignment();
         while (parentAssignment != null) {
            assignments.add(parentAssignment);
            parentAssignment = parentAssignment.getParentAssignment();
         }

         assignments.add(job);

         addChildren(job, assignments);
      });

      return new ArrayList<>(assignments);
   }

   private void addChildren(Assignment assignment, Set<Assignment> assignments) {

      assignments.addAll(assignment.getAssignments());

      assignment.getAssignments().forEach(it -> {
         addChildren(it, assignments);
      });
   }

   private void preloadAssignmentData(Assignment assignment) {

      Hibernate.initialize(assignment);

      assignment.getEffectiveDates().forEach(Hibernate::initialize);
      assignment.getAssignmentMinMaxCoverages().forEach(Hibernate::initialize);
      assignment.getAssignmentPlannerSettings().forEach(Hibernate::initialize);

      assignment.getSalariedStandards().forEach(Hibernate::initialize);

      assignment.getTaskStandards().forEach(standard -> {
         Hibernate.initialize(standard);
         standard.getTaskStandardStaffingLevels().forEach(Hibernate::initialize);
      });

      assignment.getSpreadStandards().forEach(standard -> {
         Hibernate.initialize(standard);
         standard.getSpreadStandardRanges().forEach(range -> {
            Hibernate.initialize(range);
            range.getSpreadStandardValues().forEach(Hibernate::initialize);
         });
      });

      assignment.getRecurringTaskStandards().forEach(standard -> {
         Hibernate.initialize(standard);
         standard.getRecurringVariableWorks().forEach(Hibernate::initialize);
      });

      assignment.getAssignments().forEach(this::preloadAssignmentData);
   }

   private Map<Integer, Map<Integer, PlannerSettings>> loadPlannerSettings(List<Assignment> assignments, List<StandardSet> standardSets) {

      return assignments.stream()
                        .filter(a -> a.isJob() || a.isAssignment())
                        .collect(toMap(Assignment::getId,
                                       assignment -> standardSets.stream()
                                                                 .collect(toMap(StandardSet::getId,
                                                                                ss -> inheritedPlannerSettingsService.getSettingsIncludingStartingNode(
                                                                                   assignment,
                                                                                   ss)))));
   }
}
