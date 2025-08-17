package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.tbx.core.daterange.WeeklyDateRange;
import com.unifocus.watson.common.enums.EmployeeType;
import com.unifocus.watson.server.hibernate.entity.Employee;
import com.unifocus.watson.server.hibernate.entity.EmployeeTimeOff;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import org.joda.time.LocalDate;

import java.util.HashMap;
import java.util.Map;

public class WeeklyAvailableHours {

   private static final double HOURS_PER_TIME_OFF_REQUEST_DAY = 8.0;

   private final EmployeeData employeeData;
   private final JobData jobData;
   private final Map<LocalDate, Double> weeklyHoursAvailableMap = new HashMap<LocalDate, Double>();

   public WeeklyAvailableHours(EmployeeData employeeData, JobData jobData) {

      this.employeeData = employeeData;
      this.jobData = jobData;
   }

   public double getHoursAvailableForWeek(LocalDate weekEndDate) {

      Double weeklyHoursAvailable = weeklyHoursAvailableMap.get(weekEndDate);

      if (weeklyHoursAvailable == null) {
         weeklyHoursAvailable = calculateWeeklyHoursAvailable(WeeklyDateRange.withEndDate(weekEndDate));

         weeklyHoursAvailableMap.put(weekEndDate, weeklyHoursAvailable);
      }

      return weeklyHoursAvailable;
   }

   private double calculateWeeklyHoursAvailable(WeeklyDateRange weeklyDateRange) {

      Employee employee = employeeData.getEmployee();

      double hoursAvailable = getBaseAvailableHours(employee);

      if (employee.getEmployeeType() == EmployeeType.REGULAR || employee.getEmployeeType() == EmployeeType.PERMANENT) {

         return getAvailableHoursForRegularEmployees(weeklyDateRange, hoursAvailable);
      }

      return getAvailableHoursForVariableEmployees(hoursAvailable);
   }

   private double getBaseAvailableHours(Employee employee) {

      Double hoursAvailable = employee.getHoursAvailable();

      if (hoursAvailable != null) {

         return hoursAvailable;
      }

      return employee.getWorkClass().getHoursAvailable();
   }

   private double getAvailableHoursForVariableEmployees(double hoursAvailable) {

      double tempHoursAvailable = hoursAvailable;

      if (jobData.getJob().isBalanceSchedules()) {
         tempHoursAvailable *= jobData.getBalanceFactor();

         if (jobData.getBalanceLevel() > 0) {
            tempHoursAvailable += (jobData.getAverageShiftLength() * jobData.getBalanceLevel());
         }

         if (tempHoursAvailable > hoursAvailable) {
            tempHoursAvailable = hoursAvailable;
         }
      }

      return tempHoursAvailable;
   }

   private double getAvailableHoursForRegularEmployees(WeeklyDateRange weeklyDateRange, double hoursAvailable) {

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();

      for (EmployeeTimeOff employeeTimeOff : dataSet.getTimeOffRequests()) {

         for (LocalDate timeOffDate : employeeTimeOff.toDateRange()) {

            if (weeklyDateRange.containsDate(timeOffDate)) {

               hoursAvailable -= HOURS_PER_TIME_OFF_REQUEST_DAY;
            }
         }
      }

      return hoursAvailable;
   }
}
