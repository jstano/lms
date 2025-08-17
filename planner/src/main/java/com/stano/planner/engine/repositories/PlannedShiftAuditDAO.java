package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.EmployeeShift;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.PlannedShiftAudit;
import com.stano.planner.engine.entities.Property;

import java.util.List;

public interface PlannedShiftAuditDAO {
   PlannedShiftAudit createDeleteAudit(Property property, PlannedShift oldShift, EmployeeShift oldScheduledShift);

   PlannedShiftAudit createModifyAudit(Property property, PlannedShift oldShift, EmployeeShift oldScheduledShift, PlannedShift newShift, EmployeeShift newScheduledShift);

   void saveAll(List<PlannedShiftAudit> plannedShiftAudits);

   void saveAddAudit(Property property, List<PlannedShift> openShifts);
}
