package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.DistributionMethod;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.NonFlowedDistributionMethod;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType;
import com.stano.planner.engine.entities.WorkType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.Distributor;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorFactory;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.engine.workcontent.utlities.ShiftRelatedStandardsFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ShiftRelatedStandardsGenerator {

   @Autowired private ShiftRelatedStandardsFilter shiftRelatedFilter;
   @Autowired private WorkTotalMinutesCalculator workTotalMinutesCalculator;
   @Autowired private DistributorFactory distributorFactory;

   public List<List<DistributionItem>> generate(PlannerModel plannerModel, LocalDate shiftDate, GeneratorParameters generatorParameters) {

      List<List<DistributionItem>> results = new ArrayList<List<DistributionItem>>();

      results.addAll(handleNonFlowedStandards(plannerModel, shiftDate, generatorParameters));

      results.addAll(handleOtherStandards(plannerModel, shiftDate, generatorParameters));

      return results;
   }


   private List<List<DistributionItem>> handleNonFlowedStandards(PlannerModel plannerModel,
                                                                 LocalDate shiftDate,
                                                                 GeneratorParameters generatorParameters) {

      List<List<DistributionItem>> results = new ArrayList<>();

      Map<NonFlowedDistributionMethod, List<ShiftRelatedStandard>> nonFlowedStandardsMap = getNonFlowedStandards(generatorParameters);

      for (NonFlowedDistributionMethod nonFlowedDistributionMethod : nonFlowedStandardsMap.keySet()) {
         double workTotal = 0.0;

         for (ShiftRelatedStandard shiftRelatedStandard : nonFlowedStandardsMap.get(nonFlowedDistributionMethod)) {
            KBI kbi = shiftRelatedStandard.getKbi();
            int kbiValue = getKBIValue(plannerModel, shiftRelatedStandard, shiftDate);

            if (kbiIsOpen(generatorParameters, kbi, kbiValue)) {
               workTotal += workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard, kbiValue, shiftDate, generatorParameters, plannerModel);

               plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard);
            }
         }

         Distributor distributor = distributorFactory.getNonFlowedDistributor(nonFlowedDistributionMethod);

         List<DistributionItem> resultArray = distributor.distribute(workTotal, generatorParameters);
         plannerModel.createNewNonFlowedWorkContentLogDetail();
         plannerModel.addDistributionListToCurrentWorkLogDetail(resultArray, WorkContentLogDetailArrayType.MINUTES);

         results.add(resultArray);
      }

      return results;
   }

   private boolean kbiIsOpen(GeneratorParameters generatorParameters, KBI kbi, int kbiValue) {
      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      return plannerModel.getForecastStructure().kbiIsOpen(kbi, plannerModel.getStandardSet(), generatorParameters.getShiftDate(), kbiValue);
   }

   private List<List<DistributionItem>> handleOtherStandards(PlannerModel plannerModel,
                                                             LocalDate shiftDate,
                                                             GeneratorParameters generatorParameters) {

      List<List<DistributionItem>> results = new ArrayList<List<DistributionItem>>();
      for (ShiftRelatedStandard shiftRelatedStandard : getStandardsOtherThanNonFlowed(generatorParameters)) {

         int kbiValue = getKBIValue(plannerModel, shiftRelatedStandard, shiftDate);

         double workTotal = workTotalMinutesCalculator.calculateMinutes(shiftRelatedStandard, kbiValue, shiftDate, generatorParameters, plannerModel);
         plannerModel.createNewWorkContentLogDetail(shiftRelatedStandard);

         if (shiftRelatedStandard.getDistributionMethod() != DistributionMethod.FILL_GAPS) {
            Distributor distributor = distributorFactory.getDistributor(shiftRelatedStandard);

            List<DistributionItem> resultArray = distributor.distribute(workTotal, shiftRelatedStandard, generatorParameters);
            plannerModel.addDistributionListToCurrentWorkLogDetail(resultArray, WorkContentLogDetailArrayType.MINUTES);

            results.add(resultArray);
         }

      }
      return results;
   }


   private Map<NonFlowedDistributionMethod, List<ShiftRelatedStandard>> getNonFlowedStandards(GeneratorParameters generatorParameters) {

      Map<NonFlowedDistributionMethod, List<ShiftRelatedStandard>> nonFlowedStandardsMap = new HashMap<NonFlowedDistributionMethod, List<ShiftRelatedStandard>>();

      for (ShiftRelatedStandard shiftRelatedStandard : shiftRelatedFilter.filterStandardsForNonStaff(generatorParameters)) {
         if (shiftRelatedStandard.getDistributionMethod() == DistributionMethod.NON_FLOWED) {
            List<ShiftRelatedStandard> list = nonFlowedStandardsMap.get(shiftRelatedStandard.getNonFlowedDistributionMethod());
            if (list == null) {
               list = new ArrayList<ShiftRelatedStandard>();
               nonFlowedStandardsMap.put(shiftRelatedStandard.getNonFlowedDistributionMethod(), list);
            }
            list.add(shiftRelatedStandard);
         }
      }
      return nonFlowedStandardsMap;
   }


   private List<ShiftRelatedStandard> getStandardsOtherThanNonFlowed(GeneratorParameters generatorParameters) {

      List<ShiftRelatedStandard> standardList = new ArrayList<ShiftRelatedStandard>();

      for (ShiftRelatedStandard shiftRelatedStandard : shiftRelatedFilter.filterStandardsForNonStaff(generatorParameters)) {
         if (shiftRelatedStandard.getDistributionMethod() != DistributionMethod.NON_FLOWED) {
            standardList.add(shiftRelatedStandard);
         }
      }


      return standardList;
   }


   private int getKBIValue(PlannerModel plannerModel, ShiftRelatedStandard shiftRelatedStandard, LocalDate shiftDate) {

      if (shiftRelatedStandard.getWorkType() == WorkType.WEEKLY) {
         return plannerModel.getKbiValueForWeek(shiftRelatedStandard.getKbi(), shiftDate);
      }

      return plannerModel.getKbiValue(shiftRelatedStandard.getKbi(), shiftDate);
   }
}
