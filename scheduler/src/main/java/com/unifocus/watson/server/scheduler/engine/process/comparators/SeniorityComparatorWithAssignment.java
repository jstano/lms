package com.unifocus.watson.server.scheduler.engine.process.comparators;

import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import org.joda.time.LocalDate;

public interface SeniorityComparatorWithAssignment {

   int compare(Assignment job, Assignment assignment, LocalDate shiftDate, EmployeeData employeeData1, EmployeeData employeeData2);
}
