package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.Property;

import java.util.List;

public interface AssignmentDAO {
   List<Assignment> findAssignmentsFromJobIDs(List<Integer> jobIDs);

   Assignment findByID(int jobID);

   List<Assignment> findAllWithParent(Assignment assignment);

   List<Assignment> getAssignmentsAtJobLevel(Property property);
}
