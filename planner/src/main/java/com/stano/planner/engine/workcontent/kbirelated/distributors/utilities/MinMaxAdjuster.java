package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.WorkContentLogArrayType;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.TIntPair;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MinMaxAdjuster {

   private MinimumValuesAdjuster minimumValuesAdjuster = new MinimumValuesAdjuster();
   private MaximumValuesAdjuster maximumValuesAdjuster = new MaximumValuesAdjuster();
   private AssignmentMinMaxToDistributionConverter assignmentMinMaxToDistributionConverter = new AssignmentMinMaxToDistributionConverter();
   private AssignmentMinMaxCoverageFilter assignmentMinMaxCoverageFilter = new AssignmentMinMaxCoverageFilter();

   public List<DistributionItem> applyMinMaxValuesToList(List<DistributionItem> bodiesPerPeriod,
                                                         GeneratorParameters generatorParameters,
                                                         List<WorkContentLogArrayType> arrayTypes) {


      List<TIntPair> staffValues = assignmentMinMaxCoverageFilter.getMinMaxCoverage(generatorParameters);

      assignmentMinMaxToDistributionConverter.populateDistributionListWithMinMaxPerPeriod(staffValues, generatorParameters);


      List<DistributionItem> minList = minimumValuesAdjuster.applyMinimumValuesToBodies(bodiesPerPeriod,
                                                                                        assignmentMinMaxToDistributionConverter.getMinDistributionItemList(),
                                                                                        generatorParameters);

      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(minList, arrayTypes.get(0));
      List<DistributionItem> maxList = maximumValuesAdjuster.applyMaximumValuesToBodies(minList,
                                                                                        assignmentMinMaxToDistributionConverter.getMaxDistributionItemList(),
                                                                                        generatorParameters);

      generatorParameters.getPlannerModel().addDistributionItemArrayToCurrentWorkLog(maxList, arrayTypes.get(1));
      return maxList;
   }


}
