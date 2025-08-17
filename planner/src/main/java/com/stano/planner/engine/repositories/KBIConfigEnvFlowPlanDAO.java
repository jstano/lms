package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.KBIConfigEnvFlowPlan;

import java.util.List;

public interface KBIConfigEnvFlowPlanDAO {
   List<KBIConfigEnvFlowPlan> findAllForKBISet(int kbiSetId);
}
