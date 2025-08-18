package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.KbiId;
import com.stano.planner.engine.entities.TempFlowPattern;
import com.unifocus.framework.daterange.DateRange;

import java.util.List;

public interface TempFlowPatternDAO {
   List<TempFlowPattern> getTempFlowPatternsForKBIIdsAndDateRange(List<KbiId> kbiIds, DateRange dateRange);
}
