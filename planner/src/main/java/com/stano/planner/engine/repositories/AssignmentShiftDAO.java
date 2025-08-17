package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.AssignmentShift;

import java.util.List;

public interface AssignmentShiftDAO {
   List<AssignmentShift> findByStandardSetIdsAndAssignmentIds(List<Integer> standardSetIds, List<Integer> assignmentIds);
}
