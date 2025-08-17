package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.Property;

public interface PropertyDAO {
   Property findById(int propertyId);
}
