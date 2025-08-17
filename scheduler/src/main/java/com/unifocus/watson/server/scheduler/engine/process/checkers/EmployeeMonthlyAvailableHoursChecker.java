package com.unifocus.watson.server.scheduler.engine.process.checkers;

import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.watson.common.enums.PropertyDataKey;
import com.unifocus.watson.common.enums.ScheduleMode;
import com.unifocus.watson.common.labor.contract.ContractCalculator;
import com.unifocus.watson.server.dao.PropertyDataDAO;
import com.unifocus.watson.server.hibernate.entity.Assignment;
import com.unifocus.watson.server.hibernate.entity.EmployeeJobStatus;
import com.unifocus.watson.server.hibernate.entity.EmployeeShift;
import com.unifocus.watson.server.hibernate.entity.Property;
import com.unifocus.watson.server.labor.calcshift.ScheduleCalcDataSet;
import com.unifocus.watson.server.labor.contract.ContractCalculatorProvider;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class EmployeeMonthlyAvailableHoursChecker extends AbstractCanWorkChecker {

   @Autowired private ContractCalculatorProvider contractCalculatorProvider;

   @Autowired private PropertyDataDAO propertyDataDAO;

   @Override
   public boolean canEmployeeWorkShift(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      if (scheduleModel.getProperty().getScheduleMode() != ScheduleMode.MONTHLY) {
         return true;
      }

      double hoursAvailable = getHoursAvailable(scheduleModel, employeeData, employeeShift);
      double hoursScheduled = getScheduledHoursForWeek(employeeData, scheduleModel.getDateRange());

      return hoursScheduled <= hoursAvailable;
   }

   private double getHoursAvailable(ScheduleModel scheduleModel, EmployeeData employeeData, EmployeeShift employeeShift) {

      Assignment job = employeeShift.getJob();
      Property property = job.getProperty();
      EmployeeJobStatus homeEmployeeJobStatus = employeeData.getEmployee().getFirstHomeEmployeeJobStatusForPeriod(scheduleModel.getDateRange());

      double weeklyContractHours = homeEmployeeJobStatus.getContractHours();

      if(weeklyContractHours == 0 && propertyDataDAO.getValueAsBoolean(scheduleModel.getProperty(), PropertyDataKey.showContractHoursForHourly, false)) {
         weeklyContractHours = employeeData.getEmployee().getHoursAvailable();
      }

      ContractCalculator contractCalculator = contractCalculatorProvider.createCalculator(property.getPayPeriodType(),
                                                                                          property.getScheduleMode());

      double monthlyContractHours = contractCalculator.contractHoursForPayPeriod(weeklyContractHours, scheduleModel.getDateRange());
      double totalAccrualHours = employeeData.getDataSet().getTotalAccrualHours();

      return monthlyContractHours - totalAccrualHours;
   }

   private double getScheduledHoursForWeek(EmployeeData employeeData, DateRange dateRange) {

      double scheduledHoursForWeek = 0.0;

      ScheduleCalcDataSet dataSet = employeeData.getDataSet();

      for (EmployeeShift employeeShift : dataSet.getShiftsForDateRange(dateRange)) {

         scheduledHoursForWeek += employeeShift.getNetHours();
      }

      return scheduledHoursForWeek;
   }
}
