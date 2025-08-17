package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.EmployeeShiftRequest;
import com.stano.planner.engine.entities.PlannedShift;

import java.util.List;

public interface EmployeeShiftRequestDAO {
   List<EmployeeShiftRequest> getPendingRequestsForPlannedShifts(List<PlannedShift> plannedShiftList);
}
