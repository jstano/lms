package com.unifocus.watson.server.scheduler.engine.misc;

import com.unifocus.tbx.core.DTUtil;
import com.unifocus.tbx.core.datetimerange.DateTimeRange;
import com.unifocus.watson.common.enums.PunchSource;
import com.unifocus.watson.common.enums.PunchType;
import com.unifocus.watson.common.enums.Rounded;
import com.unifocus.watson.common.enums.ShiftSource;
import com.unifocus.watson.common.enums.ShiftType;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.EmployeeShiftPunch;
import com.unifocus.watson.server.hibernate.entity.PlannedShift;
import com.unifocus.watson.server.hibernate.entity.ShiftCategory;
import org.joda.time.LocalDateTime;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeShiftCreator {

   public EmployeeShift createShift(Employee employee,
                                    Assignment job,
                                    Assignment assignment,
                                    DateTimeRange dateTimeRange,
                                    ShiftCategory shiftCategory,
                                    int flags) {

      LocalDateTime startDateTime = dateTimeRange.getStartDateTime();
      LocalDateTime endDateTime = dateTimeRange.getEndDateTime();

      if (shiftCategory == null) {
         shiftCategory = job.getProperty().getDefaultShiftCategory();
      }

      EmployeeShift employeeShift = new EmployeeShift();
      employeeShift.setEmployee(employee);
      employeeShift.setJob(job);
      employeeShift.setAssignment(assignment);
      employeeShift.setShiftDate(startDateTime.toLocalDate());
      employeeShift.setStartDateTime(startDateTime);
      employeeShift.setEndDateTime(endDateTime);
      employeeShift.setShiftType(ShiftType.SCHEDULE);
      employeeShift.setSource(ShiftSource.AUTO);
      employeeShift.setShiftCategory(shiftCategory);
      employeeShift.setCreatedOnDT(DTUtil.now());
      employeeShift.setFlags(flags);

      employeeShift.addPunch(createPunch(employee, startDateTime, PunchType.IN));
      employeeShift.addPunch(createPunch(employee, endDateTime, PunchType.OUT));

      return employeeShift;
   }

   public EmployeeShift createShift(Employee employee, PlannedShift plannedShift, ShiftCategory shiftCategory, int flags) {
      EmployeeShift employeeShift = createShift(employee, plannedShift.getJob(), plannedShift.getAssignment(), plannedShift.toDateTimeRange(), shiftCategory, flags);
      employeeShift.setPlannedShift(plannedShift);

      return employeeShift;
   }

   public EmployeeShiftPunch createPunch(Employee employee, LocalDateTime punchDateTime, PunchType punchType) {

      EmployeeShiftPunch employeeShiftPunch = new EmployeeShiftPunch();

      employeeShiftPunch.setPunchType(punchType);
      employeeShiftPunch.setRawPunch(punchDateTime.toString("HH:mm"));
      employeeShiftPunch.setPunchTime(punchDateTime);
      employeeShiftPunch.setAdjTime(punchDateTime);
      employeeShiftPunch.setRoundedTime(punchDateTime);
      employeeShiftPunch.setSource(PunchSource.AUTO);
      employeeShiftPunch.setRounded(Rounded.NONE);
      employeeShiftPunch.setBadgeNo(employee.getEmpID());

      return employeeShiftPunch;
   }
}
