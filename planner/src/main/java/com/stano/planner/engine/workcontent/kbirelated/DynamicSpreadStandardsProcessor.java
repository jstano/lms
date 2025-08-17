package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.DynamicSpreadStandard;
import com.stano.planner.engine.entities.SpreadStandard;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.stano.planner.engine.workcontent.utlities.DynamicSpreadService;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.engine.workcontent.utlities.SpreadStandardDetailFilter;
import com.stano.planner.util.TimeUtil;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DynamicSpreadStandardsProcessor {

   @Autowired private DistributionItemListCreator distributionItemListCreator;
   @Autowired private SpreadStandardDetailFilter spreadStandardDetailFilter;

   public List<DistributionItem> processSpreadStandards(PlannerModel plannerModel,
                                                        GeneratorParameters generatorParameters,
                                                        SpreadStandard spreadStandard) {

      DynamicSpreadService dynamicSpreadService = plannerModel.getDynamicSpreadProvider().getService(spreadStandard.getKbi(),
                                                                                                     generatorParameters.getShiftDateRange());
      if (dynamicSpreadService.isEmpty()) {
         return null;
      }
      return buildDistributionList(dynamicSpreadService, generatorParameters, spreadStandard);
   }

   private List<DistributionItem> buildDistributionList(DynamicSpreadService dynamicSpreadService,
                                                        GeneratorParameters generatorParameters,
                                                        SpreadStandard spreadStandard) {

      DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength = generatorParameters.getShiftDateRange();
      List<DistributionItem> distributionItemList = distributionItemListCreator.createArray(dateTimeRangeWithPeriodLength);

      int distributionArrayStartIndex = TimeUtil.convertTimeToIndexRoundDown(dateTimeRangeWithPeriodLength.getDateTimeRange()
                                                                                                          .getStartDateTime()
                                                                                                          .toLocalTime(),
                                                                             generatorParameters.getPlannerSettings().getPeriodLength());

      for (int i = 0; i < dynamicSpreadService.getDynamicSpreadValues().size(); i++) {
         distributionItemList.get(distributionArrayStartIndex + i)
                             .addToPeriodValue(calculateWork(dynamicSpreadService.getDynamicSpreadValues().get(i),
                                                             generatorParameters,
                                                             spreadStandard));
      }

      return distributionItemList;
   }

   private double calculateWork(int dynamicSpreadValue, GeneratorParameters generatorParameters, SpreadStandard spreadStandard) {

      DynamicSpreadStandard dynamicSpreadStandard = (DynamicSpreadStandard)spreadStandardDetailFilter.getSpreadStandardDetail(dynamicSpreadValue,
                                                                                                                              generatorParameters.getPlannerModel(),
                                                                                                                              generatorParameters.getShiftDate(),
                                                                                                                              spreadStandard);
      if (dynamicSpreadStandard == null) {
         return 0;
      }
      switch (spreadStandard.getDynamicSpreadUnitType()) {
         case UNITS_PER_PERSON:
            return dynamicSpreadValue / dynamicSpreadStandard.getValue() * generatorParameters.getPlannerSettings().getPeriodLength();
         case MINUTES_PER_UNIT:
            return dynamicSpreadValue * dynamicSpreadStandard.getValue();
         default:
            return 0;
      }
   }
}
