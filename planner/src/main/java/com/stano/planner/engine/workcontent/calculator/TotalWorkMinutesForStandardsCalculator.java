package com.stano.planner.engine.workcontent.calculator;

import com.stano.planner.engine.entities.AssignmentShiftDetail;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.ShiftRelatedStandardValue;
import com.stano.planner.engine.entities.WorkContentLogDetail;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardValueFilter;
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardsFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class TotalWorkMinutesForStandardsCalculator {

   @Autowired private AssignmentShiftDetailService assignmentShiftDetailService;
   @Autowired private ShiftRelatedStandardsFilter shiftRelatedStandardsFilter;
   @Autowired private ShiftRelatedStandardValueFilter shiftRelatedStandardValueFilter;
   @Autowired private CalculateWorkMinutesPerUnit calculateWorkMinutesPerUnit;

   public int totalWorkMinutes(GeneratorParameters generatorParameters) {

      int totalWork = 0;
      AssignmentShiftDetail assignmentShiftDetail;
      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      LocalDate shiftDate = generatorParameters.getShiftDate();

      for (ShiftRelatedStandard shiftRelatedStandard : shiftRelatedStandardsFilter.filterStandardsForNonStaff(generatorParameters)) {

         assignmentShiftDetail = assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate,
                                                                                       shiftRelatedStandard.getKbi(),
                                                                                       plannerModel,
                                                                                       generatorParameters.getAssignmentShift());

         // if assignmentShiftDetails are not defined, no need to go thru the rest of the calculations
         if (assignmentShiftDetail != null) {
            int kbiValue = plannerModel.getKbiValue(shiftRelatedStandard.getKbi(), shiftDate);

            ShiftRelatedStandardValue shiftRelatedStandardValue = shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue,
                                                                                                                               plannerModel,
                                                                                                                               shiftDate,
                                                                                                                               shiftRelatedStandard);

            if (shiftRelatedStandardValue != null) {
               int suppressValue = shiftRelatedStandard.getSuppressValue();
               WorkContentLogDetail workContentLogDetail = plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard);
               workContentLogDetail.setSuppressValue(suppressValue);
               workContentLogDetail.setStandardValue(shiftRelatedStandardValue.getValue());

               double shiftLength = Math.min(generatorParameters.getPlannerSettings().getMaxShift(),
                                             generatorParameters.getAssignmentShiftDetail().getShiftLength());
               int suppressedKbiValue = Math.max((kbiValue - suppressValue), 0);
               totalWork += calculateWorkMinutesPerUnit.calculate(shiftRelatedStandard.getUnits(),
                                                                  shiftRelatedStandardValue.getValue(),
                                                                  suppressedKbiValue,
                                                                  shiftLength,
                                                                  workContentLogDetail);

            }
         }
      }
      return totalWork;
   }
}
