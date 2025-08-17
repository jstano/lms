package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.SpreadStandard;
import com.stano.planner.engine.entities.SpreadStandardValue;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.FlowPlanSpreadDistributor;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.engine.workcontent.utlities.SpreadStandardDetailFilter;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class FixedSpreadStandardsProcessor {

   @Autowired private SpreadStandardDetailFilter spreadStandardDetailFilter;
   @Autowired private FlowPlanSpreadDistributor flowPlanSpreadDistributor;

   public List<DistributionItem> processSpreadStandards(PlannerModel plannerModel,
                                                        LocalDate shiftDate,
                                                        GeneratorParameters generatorParameters,
                                                        SpreadStandard spreadStandard) {

      int kbiValue = plannerModel.getKbiValue(spreadStandard.getKbi(), shiftDate);

      SpreadStandardValue spreadStandardValue = (SpreadStandardValue)spreadStandardDetailFilter.getSpreadStandardDetail(kbiValue, plannerModel, shiftDate, spreadStandard);

      if (spreadStandardValue != null) {
         plannerModel.getCurrentWorkLogDetail().setKbiValue(kbiValue);
         plannerModel.getCurrentWorkLogDetail().setFromVolume(spreadStandardValue.getSpreadStandardRange().getFromVolume());
         plannerModel.getCurrentWorkLogDetail().setToVolume(spreadStandardValue.getSpreadStandardRange().getToVolume());
         DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength = generatorParameters.getShiftDateRange();

         return flowPlanSpreadDistributor.spreadIt(spreadStandardValue, dateTimeRangeWithPeriodLength);
      }
      return null;
   }
}
