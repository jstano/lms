package com.stano.planner.engine.workcontent.simplenonflowed;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.AssignmentShiftDetail;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.WorkContent;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.calculator.TotalWorkMinutesForStandardsCalculator;
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService;
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
class SimpleNonFlowedStandardsProcessor {

   @Autowired private EffectiveDateFilter effectiveDateFilter;
   @Autowired private TotalWorkMinutesForStandardsCalculator totalWorkMinutesForStandardsCalculator;
   @Autowired private SimpleNonFlowedCalculator simpleNonFlowedCalculator;
   @Autowired private AssignmentShiftDetailService assignmentShiftDetailService;
   @Autowired private SimpleNonFlowedWorkContentCreator simpleNonFlowedWorkContentCreator;

   public List<WorkContent> processStandards(Assignment job,
                                             PlannerModel plannerModel,
                                             PlannerSettings plannerSettings) {

      List<WorkContent> workContents = new ArrayList<WorkContent>();

      for (LocalDate shiftDate : effectiveDateFilter.getEffectiveDates(plannerSettings, plannerModel.getDates())) {

         processStandardsForDate(job, plannerModel, plannerSettings, shiftDate, workContents);
      }

      return workContents;
   }

   public List<WorkContent> processStandards(Assignment job,
                                             LocalDate shiftDate,
                                             PlannerModel plannerModel,
                                             PlannerSettings plannerSettings) {

      List<WorkContent> workContents = new ArrayList<WorkContent>();
      processStandardsForDate(job, plannerModel, plannerSettings, shiftDate, workContents);
      return workContents;
   }

   private void processStandardsForDate(Assignment job,
                                        PlannerModel plannerModel,
                                        PlannerSettings plannerSettings,
                                        LocalDate shiftDate,
                                        List<WorkContent> workContents) {

      for (AssignmentShift shift : job.getShiftsForStandardSet(plannerModel.getStandardSet())) {

         AssignmentShiftDetail assignmentShiftDetail = assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, null, plannerModel, shift);

         GeneratorParameters generatorParameters = new GeneratorParameters(plannerModel, job, plannerSettings, shiftDate, assignmentShiftDetail);

         plannerModel.createNewWorkContentLog(generatorParameters);
         int totalWork = totalWorkMinutesForStandardsCalculator.totalWorkMinutes(generatorParameters);

         if (totalWork > 0) {
            SimpleNonFlowedCalculationResult simpleNonFlowedCalculationResult = simpleNonFlowedCalculator.calculate(generatorParameters,
                                                                                                                    totalWork);

            workContents.addAll(simpleNonFlowedWorkContentCreator.createWorkContentFromShifts(simpleNonFlowedCalculationResult,
                                                                                              generatorParameters));
         }
      }
   }
}
