package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.Environments;
import com.stano.planner.engine.entities.Property;

public interface EnvironmentDAO {
   Environments getEnvironments(Property property);
}
