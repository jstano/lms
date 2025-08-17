package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;

import java.util.List;

public interface FlowPatternToDistributionConverter {

   List<DistributionItem> getConvertedFlowPatternList(List<DistributionItem> convertListToPopulate, int flowPatternSizeInMinutes);

}
