package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.KBILaborConfig;

import java.util.List;

public interface KBILaborConfigDAO {
   List<KBILaborConfig> findAllForKBISet(int kbiSetId);
}
