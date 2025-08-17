package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.ShiftRelatedStandard;

import java.util.List;

public interface ShiftRelatedStandardDAO {
   List<ShiftRelatedStandard> findByStandardSetIdsAndAssignmentIds(List<Integer> standardSetIds, List<Integer> assignmentIds);
}
