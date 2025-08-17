package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class NonStaffRelatedStandardsProcessor {

   @Autowired private ShiftRelatedStandardsGenerator shiftRelatedStandardsGenerator;
   @Autowired private SpreadStandardsGenerator spreadStandardsGenerator;
   @Autowired private RecurringStandardsGenerator recurringStandardsGenerator;

   public List<List<DistributionItem>> processNonStaffRelatedStandards(GeneratorParameters generatorParameters) {

      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      LocalDate shiftDate = generatorParameters.getShiftDate();

      List<List<DistributionItem>> distributorResults = new ArrayList<List<DistributionItem>>();

      distributorResults.addAll(shiftRelatedStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters));

      distributorResults.addAll(spreadStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters));

      distributorResults.add(recurringStandardsGenerator.generate(plannerModel, shiftDate, generatorParameters));

      return distributorResults;
   }
}
