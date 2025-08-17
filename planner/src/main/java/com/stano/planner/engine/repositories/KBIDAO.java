package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.Property;

import java.util.List;

public interface KBIDAO {
   List<KBI> findAllForProperty(Property property);
}
