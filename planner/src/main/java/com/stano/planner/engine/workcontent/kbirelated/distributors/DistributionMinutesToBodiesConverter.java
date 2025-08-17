package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DistributionMinutesToBodiesConverter {

   public List<DistributionItem> convert(GeneratorParameters generatorParameters, List<DistributionItem> aggregatedMinutes) {

      DistributionItemListCreator distributionItemListCreator = new DistributionItemListCreator();
      List<DistributionItem> results = distributionItemListCreator.createArray(generatorParameters);
      int periodLength = generatorParameters.getPlannerSettings().getPeriodLength();

      for (int counter = 0; counter < aggregatedMinutes.size(); counter++) {
         double value = aggregatedMinutes.get(counter).getValuePerPeriod() / periodLength;
         int rounded = roundBodies(generatorParameters, value);

         results.get(counter).addToPeriodValue(rounded);
      }

      return results;
   }


   private int roundBodies(GeneratorParameters generatorParameters, double value) {

      double roundingThresholdBelowOne = generatorParameters.getPlannerSettings().getRoundingThresholdBelowOne();
      double roundingThresholdAboveOne = generatorParameters.getPlannerSettings().getRoundingThresholdAboveOne();

      if (value == 0.0) {
         return 0;
      }
      if (value < 1.0) {
         return roundWithRoundingThresholdBelowOne(value, roundingThresholdBelowOne);
      }

      return roundWithRoundingThresholdAboveOne(value, roundingThresholdAboveOne);
   }

   private int roundWithRoundingThresholdBelowOne(double value, double roundingThresholdBelowOne) {

      if (roundingThresholdBelowOne == 0.0) {
         if (Numbers.round(value) > roundingThresholdBelowOne) {
            return 1;
         }
      }
      else {
         if (Numbers.round(value) >= roundingThresholdBelowOne) {
            return 1;
         }
      }

      return 0;
   }


   private int roundWithRoundingThresholdAboveOne(double value, double roundingThresholdAboveOne) {

      if (roundingThresholdAboveOne == 0.0) {
         if (Numbers.round(value - (int)value, 4) > roundingThresholdAboveOne) {
            return (int)value + 1;
         }
      }
      else {
         if (Numbers.round(value - (int)value, 4) >= roundingThresholdAboveOne) {
            return (int)value + 1;
         }
      }

      return (int)value;
   }
}
