package com.stano.planner.engine.workcontent.salaried;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.AssignmentShiftDetail;
import com.stano.planner.engine.entities.JobLaborData;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.SalariedStandard;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService;
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class SalariedStandardProcessor {
   @Autowired private EffectiveDateFilter effectiveDateFilter;
   @Autowired private AssignmentShiftDetailService assignmentShiftDetailService;
   @Autowired private SalaryCalculator salaryCalculator;

   public List<JobLaborData> processStandards(Assignment job, PlannerModel plannerModel, PlannerSettings plannerSettings) {
      List<JobLaborData> jobLaborDataList = new ArrayList<JobLaborData>();

      for (LocalDate shiftDate : effectiveDateFilter.getEffectiveDates(plannerSettings, plannerModel.getDates())) {
         double hours = calculateWorkForAllShifts(job, plannerModel, shiftDate);
         jobLaborDataList.add(createJobLaborData(job, shiftDate, hours));
      }

      return jobLaborDataList;
   }

   public List<JobLaborData> processStandards(Assignment job, LocalDate shiftDate, PlannerModel plannerModel, PlannerSettings plannerSettings) {
      return Arrays.asList(createJobLaborData(job, shiftDate, calculateWorkForAllShifts(job, plannerModel, shiftDate)));
   }

   private double calculateWorkForAllShifts(Assignment job, PlannerModel plannerModel, LocalDate shiftDate) {
      double totalWork = 0.0;
      StandardSet standardSet = getStandardSet(plannerModel, shiftDate);

      for (AssignmentShift shift : job.getShiftsForStandardSet(standardSet)) {
         totalWork += calculateWorkForSingleShift(job, plannerModel, shiftDate, shift, standardSet);
      }

      return totalWork;
   }

   private double calculateWorkForSingleShift(Assignment job,
                                              PlannerModel plannerModel,
                                              LocalDate shiftDate,
                                              AssignmentShift shift,
                                              StandardSet standardSet) {
      AssignmentShiftDetail assignmentShiftDetail = assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate,
                                                                                                          null,
                                                                                                          plannerModel,
                                                                                                          shift);

      if (assignmentShiftDetail != null && assignmentShiftDetail.hasTimes()) {
         return processStandardsForShiftDetail(job, standardSet, shiftDate, shift);
      }

      return 0.0;
   }

   private double processStandardsForShiftDetail(Assignment job,
                                                 StandardSet standardSet,
                                                 LocalDate shiftDate,
                                                 AssignmentShift shift) {
      SalariedStandard salariedStandard = job.getSalariedStandardsForStandardSetAndShift(standardSet, shift);

      if (salariedStandard != null) {
         return salaryCalculator.calculate(salariedStandard, shiftDate);
      }

      return 0.0;
   }

   private JobLaborData createJobLaborData(Assignment job, LocalDate shiftDate, double hours) {
      return new JobLaborData(job, shiftDate, hours, null);
   }

   private StandardSet getStandardSet(PlannerModel plannerModel, LocalDate shiftDate) {
      return plannerModel.isDynamicStandardSetsMode() ? plannerModel.getStandardSetForDate(shiftDate) : plannerModel.getStandardSet();
   }
}
