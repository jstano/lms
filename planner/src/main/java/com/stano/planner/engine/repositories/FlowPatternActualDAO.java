package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.FlowPatternActual;
import com.stano.planner.engine.entities.Property;
import com.unifocus.framework.daterange.DateRange;

import java.util.List;

public interface FlowPatternActualDAO {
   List<FlowPatternActual> findAllForPropertyAndDateRange(Property property, DateRange dateRange);
}
