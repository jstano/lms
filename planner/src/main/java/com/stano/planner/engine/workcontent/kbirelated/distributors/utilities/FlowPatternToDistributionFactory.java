package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.stano.planner.engine.entities.PeriodLength.*;
import static org.joda.time.DateTimeConstants.MINUTES_PER_HOUR;

@Component
public class FlowPatternToDistributionFactory {

   private static final int flowPatternSize60minutes = 24;
   private static final int flowPatternSize30minutes = 48;
   private static final int flowPatternSize15minutes = 96;
   private static final int flowPatternSize10minutes = 144;
   private static final int flowPatternSize5minutes = 288;

   public List<DistributionItem> convertFlowPatternToDistributionItemList(FlowPattern flowPattern,
                                                                          DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      DistributionItemListCreator distributionItemListCreator = new DistributionItemListCreator();
      List<DistributionItem> distributionItemList = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength);
      int flowPatternPeriodLength = convertFlowPatternToPeriodLength(flowPattern);
      FlowPatternToDistributionConverter flowPatternToDistributionConverter = getConverter(flowPattern,
                                                                                           flowPatternPeriodLength,
                                                                                           dateTimeRangeWithPeriodLength);
      return flowPatternToDistributionConverter.getConvertedFlowPatternList(distributionItemList, flowPatternPeriodLength);
   }

   private int convertFlowPatternToPeriodLength(FlowPattern flowPattern) {
      switch (flowPattern.getFlowPatternPeriod().size()) {
         case flowPatternSize60minutes:
            return MINUTES_PER_HOUR;
         case flowPatternSize30minutes:
            return THIRTY.getMinutesPerPeriod();
         case flowPatternSize15minutes:
            return FIFTEEN.getMinutesPerPeriod();
         case flowPatternSize10minutes:
            return TEN.getMinutesPerPeriod();
         case flowPatternSize5minutes:
         default:
            return FIVE.getMinutesPerPeriod();
      }
   }

   private FlowPatternToDistributionConverter getConverter(FlowPattern flowPattern, int flowPatternPeriodLength,
                                                           DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      int plannerSettingPeriodLength = dateTimeRangeWithPeriodLength.getPeriodLengthInMinutes();
      if ((plannerSettingPeriodLength == TEN.getMinutesPerPeriod() && flowPatternPeriodLength == FIFTEEN.getMinutesPerPeriod()) ||
          (plannerSettingPeriodLength == FIFTEEN.getMinutesPerPeriod() && flowPatternPeriodLength == TEN.getMinutesPerPeriod())) {
         return new LowestCommonDenominatorConverter(flowPattern, dateTimeRangeWithPeriodLength);
      }
      else if (flowPatternPeriodLength > plannerSettingPeriodLength){
         return new LargerFlowPlanToSmallerDistributionConverter(flowPattern, dateTimeRangeWithPeriodLength);
      }
      else {
         return new SmallerFlowPlanToLargerDistributionConverter(flowPattern, dateTimeRangeWithPeriodLength);
      }
   }
}
