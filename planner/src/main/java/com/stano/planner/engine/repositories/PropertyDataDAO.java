package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.entities.PropertyDataKey;

import java.time.LocalDate;

public interface PropertyDataDAO {
   int getValueAsInt(Property property, PropertyDataKey key, int defaultValue);

   boolean getValueAsBoolean(Property property, PropertyDataKey key, boolean defaultValue);

   LocalDate getValueAsDate(Property property, PropertyDataKey key, LocalDate defaultValue);
}
