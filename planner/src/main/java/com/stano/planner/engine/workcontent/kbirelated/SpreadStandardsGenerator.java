package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.SpreadStandard;
import com.stano.planner.engine.entities.SpreadStandardType;
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class SpreadStandardsGenerator {

   @Autowired private FixedSpreadStandardsProcessor fixedSpreadStandardsProcessor;
   @Autowired private DynamicSpreadStandardsProcessor dynamicSpreadStandardsProcessor;

   public List<List<DistributionItem>> generate(PlannerModel plannerModel, LocalDate shiftDate, GeneratorParameters generatorParameters) {

      List<List<DistributionItem>> results = new ArrayList<List<DistributionItem>>();
      for (SpreadStandard spreadStandard : generatorParameters.getAssignment().getSpreadStandards(plannerModel.getStandardSet())) {
         if (shouldProcessSpreadStandard(generatorParameters, spreadStandard)) {
            List<DistributionItem> spreadArray;
            if (spreadStandard.getSpreadStandardType() == SpreadStandardType.FIXED) {
               spreadArray = fixedSpreadStandardsProcessor.processSpreadStandards(plannerModel, shiftDate, generatorParameters, spreadStandard);
            }
            else {
               spreadArray = dynamicSpreadStandardsProcessor.processSpreadStandards(plannerModel, generatorParameters, spreadStandard);
            }
            if (spreadArray != null) {
               plannerModel.createNewWorkContentLogDetail(spreadStandard);
               plannerModel.addDistributionListToCurrentWorkLogDetail(spreadArray, WorkContentLogDetailArrayType.MINUTES);
               results.add(spreadArray);
            }
         }
      }
      return results;
   }

   private boolean shouldProcessSpreadStandard(GeneratorParameters generatorParameters, SpreadStandard spreadStandard) {

      return generatorParameters.getAssignmentShift().getId() == spreadStandard.getAssignmentShift().getId() && kbiIsOpen(generatorParameters,
                                                                                                                          spreadStandard);
   }

   private boolean kbiIsOpen(GeneratorParameters generatorParameters, SpreadStandard spreadStandard) {
      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      KBI kbi = spreadStandard.getKbi();
      int kbiValue = plannerModel.getKbiValue(spreadStandard.getKbi(), generatorParameters.getShiftDate());
      return plannerModel.getForecastStructure().kbiIsOpen(kbi, plannerModel.getStandardSet(), generatorParameters.getShiftDate(), kbiValue);
   }
}
