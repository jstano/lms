package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.entities.RevenueCenter;

import java.util.List;

public interface RevenueCenterDAO {
   List<RevenueCenter> findAllForProperty(Property property);
}
