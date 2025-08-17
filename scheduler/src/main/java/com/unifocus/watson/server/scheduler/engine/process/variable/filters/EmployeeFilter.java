package com.unifocus.watson.server.scheduler.engine.process.variable.filters;

import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;

public interface EmployeeFilter {

   String getName();

   boolean includeEmployee(ScheduleModel scheduleModel, EmployeeData employeeData, PlannedShift plannedShift);
}
