package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.EmployeeShift;
import com.stano.planner.engine.entities.ShiftType;
import com.unifocus.framework.daterange.DateRange;

import java.util.Collection;
import java.util.List;

public interface EmployeeShiftDAO {
   List<EmployeeShift> getEmployeeShiftsForJobsInCurrentProperty(Collection<Integer> jobIDs, DateRange dateRange, ShiftType shiftType);

   void bulkDelete(Collection<EmployeeShift> employeeShifts);

   void bulkDeleteEmployeeShiftsForJobsInCurrentProperty(Collection<Integer> jobIDs, DateRange dateRange, ShiftType shiftType);
}
