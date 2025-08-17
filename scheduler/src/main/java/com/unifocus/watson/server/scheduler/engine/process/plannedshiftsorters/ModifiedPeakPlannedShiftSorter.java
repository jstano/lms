package com.unifocus.watson.server.scheduler.engine.process.plannedshiftsorters;

import com.unifocus.tbx.core.TDouble;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeData;
import com.unifocus.watson.server.scheduler.engine.model.EmployeeList;
import com.unifocus.watson.server.scheduler.engine.model.JobData;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Component
@Scope("prototype")
public class ModifiedPeakPlannedShiftSorter extends AbstractByDayPlannedShiftSorter {

   @Override
   protected List<LocalDate> sortDates(final ScheduleModel scheduleModel, final JobData jobData) {

      List<LocalDate> peakDates = scheduleModel.getDateRange().getDates();

      final EmployeeList employeeList = scheduleModel.getEmployeeList();

      Collections.sort(peakDates, new Comparator<LocalDate>() {
         @Override
         public int compare(LocalDate date1, LocalDate date2) {

            int projectedHours1 = TDouble.round(jobData.getProjectedHours().getHoursForDate(date1));
            int projectedHours2 = TDouble.round(jobData.getProjectedHours().getHoursForDate(date2));

            int availableHours1 = TDouble.round(getAvailableHours(employeeList, jobData, date1));
            int availableHours2 = TDouble.round(getAvailableHours(employeeList, jobData, date2));

            projectedHours1 -= availableHours1;
            projectedHours2 -= availableHours2;

            // we want to sort highest to lowest
            return projectedHours2 - projectedHours1;
         }
      });

      return peakDates;
   }

   private double getAvailableHours(EmployeeList employeeList, JobData jobData, LocalDate date) {

      double availableHours = 0.0;

      for (EmployeeData employeeData : employeeList.getEmployeesWithJob(jobData.getJob(), date)) {

         availableHours += employeeData.getEffectiveAvailableHoursForDate(date);
      }

      return availableHours;
   }
}
