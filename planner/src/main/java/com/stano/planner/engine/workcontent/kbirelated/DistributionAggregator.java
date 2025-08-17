package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class DistributionAggregator {

   @Autowired private DistributionItemListCreator distributionItemListCreator;

   public List<DistributionItem> aggregate(GeneratorParameters generatorParameters, List<List<DistributionItem>> distributorResults) {

      List<DistributionItem> results = distributionItemListCreator.createArray(generatorParameters);

      for (List<DistributionItem> distributionItems : distributorResults) {
         for (int counter = 0; counter < distributionItems.size(); counter++) {
            results.get(counter).addToPeriodValue(distributionItems.get(counter).getValuePerPeriod());
         }
      }

      return results;
   }

   public List<DistributionItem> aggregate(GeneratorParameters generatorParameters,
                                           List<DistributionItem> distributorResults1,
                                           List<DistributionItem> distributorResults2) {

      return aggregate(generatorParameters, new ArrayList<>(Arrays.asList(distributorResults1, distributorResults2)));
   }
}
