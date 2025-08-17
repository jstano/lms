package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.ShiftRelatedStandardValue;
import com.stano.planner.engine.entities.TaskStandardDetail;
import com.stano.planner.engine.entities.WorkContentLogDetail;
import com.stano.planner.engine.entities.WorkType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.calculator.CalculateWorkMinutesPerUnit;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardTaskDetailFilter;
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardValueFilter;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class WorkTotalMinutesCalculator {

   @Autowired private ShiftRelatedStandardValueFilter shiftRelatedStandardValueFilter;
   @Autowired private ShiftRelatedStandardTaskDetailFilter shiftRelatedStandardTaskDetailFilter;
   @Autowired private CalculateWorkMinutesPerUnit calculateWorkMinutesPerUnit;

   public double calculateMinutes(ShiftRelatedStandard shiftRelatedStandard,
                                  int kbiValue,
                                  LocalDate shiftDate,
                                  GeneratorParameters generatorParameters,
                                  PlannerModel plannerModel) {

      WorkContentLogDetail workContentLogDetail = plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard);

      if (shiftRelatedStandard.getWorkType() == WorkType.TASK) {
         return calculateTaskStandardMinutes(shiftRelatedStandard, kbiValue, shiftDate, plannerModel, workContentLogDetail);
      }

      return calculateShiftRelatedStandardMinutes(shiftRelatedStandard, kbiValue, shiftDate, generatorParameters, plannerModel, workContentLogDetail);
   }


   private double calculateTaskStandardMinutes(ShiftRelatedStandard shiftRelatedStandard,
                                               int kbiValue,
                                               LocalDate shiftDate,
                                               PlannerModel plannerModel, WorkContentLogDetail workContentLogDetail) {

      TaskStandardDetail taskStandardDetail = shiftRelatedStandardTaskDetailFilter.getTaskStandardDetail(kbiValue,
                                                                                                         plannerModel,
                                                                                                         shiftDate,
                                                                                                         shiftRelatedStandard);

      if (taskStandardDetail != null) {
         Environment environment = plannerModel.getEnvironmentData().getEnvironmentForKBIAndDate(shiftRelatedStandard.getKbi(), shiftDate);

         if (environment == null) {
            environment = plannerModel.getEnvironments().getEnvironmentForDate(shiftDate);
         }

         return calculateWorkMinutesPerUnit.calculateFrequencyMinutes(taskStandardDetail, workContentLogDetail, kbiValue, environment);
      }
      return 0.0;
   }


   private double calculateShiftRelatedStandardMinutes(ShiftRelatedStandard shiftRelatedStandard,
                                                       int kbiValue,
                                                       LocalDate shiftDate,
                                                       GeneratorParameters generatorParameters,
                                                       PlannerModel plannerModel,
                                                       WorkContentLogDetail workContentLogDetail) {

      ShiftRelatedStandardValue shiftRelatedStandardValue = shiftRelatedStandardValueFilter.getShiftRelatedStandardValue(kbiValue,
                                                                                                                         plannerModel,
                                                                                                                         shiftDate,
                                                                                                                         shiftRelatedStandard);

      if (shiftRelatedStandardValue != null) {
         int suppressValue = shiftRelatedStandard.getSuppressValue();
         workContentLogDetail.setSuppressValue(suppressValue);
         workContentLogDetail.setKbiValue(kbiValue);
         workContentLogDetail.setFromVolume(shiftRelatedStandardValue.getShiftRelatedRange().getFromVolume());
         workContentLogDetail.setToVolume(shiftRelatedStandardValue.getShiftRelatedRange().getToVolume());
         workContentLogDetail.setStandardValue(shiftRelatedStandardValue.getValue());

         double shiftLength = Math.min(generatorParameters.getPlannerSettings().getMaxShift(),
                                       generatorParameters.getAssignmentShiftDetail().getShiftLength());
         int suppressedKbiValue = Math.max((kbiValue - suppressValue), 0);
         return calculateWorkMinutesPerUnit.calculate(shiftRelatedStandard.getUnits(),
                                                      shiftRelatedStandardValue.getValue(),
                                                      suppressedKbiValue,
                                                      shiftLength,
                                                      workContentLogDetail);

      }

      return 0.0;
   }
}
