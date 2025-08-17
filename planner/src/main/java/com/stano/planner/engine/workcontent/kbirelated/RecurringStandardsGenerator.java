package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.DurationType;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.NonFlowedDistributionMethod;
import com.stano.planner.engine.entities.RecurringTaskStandard;
import com.stano.planner.engine.entities.RecurringTaskStandardCalculationResult;
import com.stano.planner.engine.entities.RecurringVariableWork;
import com.stano.planner.engine.entities.WorkContentLogDetail;
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.Distributor;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorFactory;
import com.stano.planner.engine.workcontent.kbirelated.recurringtasks.RecurringTaskFilter;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class RecurringStandardsGenerator {

   @Autowired private DistributorFactory distributorFactory;

   public List<DistributionItem> generate(PlannerModel plannerModel, LocalDate shiftDate, GeneratorParameters generatorParameters) {
      List<DistributionItem> results = new ArrayList<DistributionItem>();

      List<RecurringTaskStandard> recurringTaskStandards = RecurringTaskFilter.filterForShiftAndDateAndStandardSet(generatorParameters.getAssignmentShift(),
                                                                                                                   shiftDate,
                                                                                                                   generatorParameters.getStandardSet().getId());

      if (!recurringTaskStandards.isEmpty()) {
         int totalWorkMinutes = calculateWorkMinutesForAllStandards(plannerModel, generatorParameters, recurringTaskStandards);

         if (totalWorkMinutes > 0) {
            Distributor distributor = distributorFactory.getNonFlowedDistributor(NonFlowedDistributionMethod.BEGINNING);

            // the NonFlowedWorkDistributor doesn't use the ShiftRelatedStandard parameter, so we pass null since we don't have one anyway
            results.addAll(distributor.distribute(totalWorkMinutes, null, generatorParameters));
            plannerModel.createNewNonFlowedWorkContentLogDetail();
            plannerModel.addDistributionListToCurrentWorkLogDetail(results, WorkContentLogDetailArrayType.MINUTES);
         }
      }
      return results;
   }

   private int calculateWorkMinutesForAllStandards(PlannerModel plannerModel, GeneratorParameters generatorParameters, List<RecurringTaskStandard> standards) {

      int totalWorkMinutes = 0;

      for (RecurringTaskStandard standard : standards) {
         if (standard.getDurationType() == DurationType.FIXED) {
            RecurringTaskStandardCalculationResult calculationResult = standard.getFixedHoursWithFormula();

            int workMinutes = Numbers.round(calculationResult.getTotalWorkHours() * DateTimeConstants.MINUTES_PER_HOUR);

            logWorkContentDetail(plannerModel, standard, 0, calculationResult, workMinutes);

            totalWorkMinutes += workMinutes;
         }
         else {
            KBI kbi = standard.getKbi();
            int kbiValue = plannerModel.getKbiValue(kbi, generatorParameters.getShiftDate());

            if (kbiIsOpen(generatorParameters, kbi, kbiValue)) {
               RecurringTaskStandardCalculationResult calculationResult = standard.getTotalVariableHoursWithFormula(kbiValue);

               int workMinutes = Numbers.round(calculationResult.getTotalWorkHours() * DateTimeConstants.MINUTES_PER_HOUR);

               logWorkContentDetail(plannerModel, standard, kbiValue, calculationResult, workMinutes);

               totalWorkMinutes += workMinutes;
            }
         }
      }

      return totalWorkMinutes;
   }

   private boolean kbiIsOpen(GeneratorParameters generatorParameters, KBI kbi, int kbiValue) {
      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      return plannerModel.getForecastStructure().kbiIsOpen(kbi, plannerModel.getStandardSet(), generatorParameters.getShiftDate(), kbiValue);
   }

   private void logWorkContentDetail(PlannerModel plannerModel,
                                     RecurringTaskStandard standard,
                                     int kbiValue,
                                     RecurringTaskStandardCalculationResult calculationResult,
                                     int workMinutes) {

      String formula = calculationResult.getFormulaDescription();
      RecurringVariableWork recurringVariableWork = calculationResult.getRecurringVariableWorkUsed();

      WorkContentLogDetail logDetail = plannerModel.createNewWorkContentLogDetail(standard);
      logDetail.setKbiValue(kbiValue);
      if (recurringVariableWork != null) {
         logDetail.setFromVolume(recurringVariableWork.getFromVolume());
         logDetail.setToVolume(recurringVariableWork.getToVolume());
      }
      logDetail.setWorkInMinutes((double)workMinutes);
      logDetail.setFormula(formula);
   }
}
