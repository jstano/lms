package com.stano.planner.engine.main.loader.laborstructure;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.main.GenerateLaborDTO;
import com.stano.planner.engine.main.GeneratorParameters;
import com.stano.planner.engine.main.services.InheritedPlannerSettingsService;
import com.stano.planner.engine.repositories.AssignmentDAO;
import com.stano.planner.engine.repositories.PropertyDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class JobLoader {

   @Autowired private AssignmentDAO assignmentDAO;
   @Autowired private PropertyDAO propertyDAO;

   private InheritedPlannerSettingsService inheritedPlannerSettingsService = new InheritedPlannerSettingsService();

   public List<Assignment> loadJobs(GenerateLaborDTO generatorParameters, StandardSet standardSet) {
      return loadJobsImpl(generatorParameters);
   }

   private List<Assignment> loadJobsImpl(GeneratorParameters generatorParameters) {
      if (!generatorParameters.getJobIDs().isEmpty()) {
         return loadJobsFromListOfJobIDs(generatorParameters.getJobIDs());
      }

      return loadJobsFromDivDptJobIDs(generatorParameters);
   }

   private List<Assignment> loadJobsFromListOfJobIDs(List<Integer> jobIDs) {
      List<Assignment> jobs = new ArrayList<Assignment>();

      for (Assignment job : assignmentDAO.findAssignmentsFromJobIDs(jobIDs)) {
         jobs.add(job);
      }

      return jobs;
   }

   private List<Assignment> loadJobsFromDivDptJobIDs(GeneratorParameters generatorParameters) {
      int divisionID = generatorParameters.getDivisionID();
      int departmentID = generatorParameters.getDepartmentID();
      int jobID = generatorParameters.getJobID();

      if (jobID != 0) {
         return loadJobsForJob(jobID);
      }

      if (departmentID != 0) {
         return loadJobsForDepartment(departmentID);
      }

      if (divisionID != 0) {
         return loadJobsForDivision(divisionID);
      }

      return loadJobsForProperty(generatorParameters.getPropertyID());
   }

   private List<Assignment> loadJobsForJob(int jobID) {
      List<Assignment> jobs = new ArrayList<Assignment>();

      jobs.add(assignmentDAO.findByID(jobID));

      return jobs;
   }

   private List<Assignment> loadJobsForDepartment(int departmentID) {
      List<Assignment> jobs = new ArrayList<Assignment>();

      for (Assignment job : assignmentDAO.findAllWithParent(assignmentDAO.findByID(departmentID))) {
         jobs.add(job);
      }

      return jobs;
   }

   private List<Assignment> loadJobsForDivision(int divisionID) {
      List<Assignment> jobs = new ArrayList<Assignment>();

      for (Assignment department : assignmentDAO.findAllWithParent(assignmentDAO.findByID(divisionID))) {
         for (Assignment job : assignmentDAO.findAllWithParent(department)) {
            jobs.add(job);
         }
      }

      return jobs;
   }

   private List<Assignment> loadJobsForProperty(int propertyID) {
      List<Assignment> jobs = new ArrayList<Assignment>();

      Property property = propertyDAO.findById(propertyID);

      for (Assignment job : assignmentDAO.getAssignmentsAtJobLevel(property)) {
         jobs.add(job);
      }

      return jobs;
   }
}
