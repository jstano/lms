package com.stano.planner.engine.workcontent.kbirelated.distributors;

import com.stano.planner.engine.entities.SpreadStandardValue;
import com.stano.planner.engine.workcontent.kbirelated.distributors.utilities.SpreadValuesToDistributionConverter;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FlowPlanSpreadDistributor {

   @Autowired private SpreadValuesToDistributionConverter spreadValuesToDistributionConverter;

   public List<DistributionItem> spreadIt(SpreadStandardValue spreadStandardValues, DateTimeRangeWithPeriodLength dateTimeRangeWithPeriodLength) {

      return spreadValuesToDistributionConverter.convertSpreadValuesToDistributionItemList(spreadStandardValues, dateTimeRangeWithPeriodLength);

   }

}
