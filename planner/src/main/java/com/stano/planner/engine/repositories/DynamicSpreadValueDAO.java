package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.DynamicSpreadValue;
import com.stano.planner.engine.entities.KbiId;
import com.stano.planner.engine.entities.ValueType;
import com.unifocus.framework.daterange.DateRange;

import java.util.List;

public interface DynamicSpreadValueDAO {
   List<DynamicSpreadValue> findByKBIIdsAndDateRangeAndType(List<KbiId> kbiIds, DateRange dateRange, ValueType valueType);
}
