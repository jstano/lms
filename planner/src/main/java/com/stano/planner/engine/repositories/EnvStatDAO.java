package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.EnvStat;
import com.stano.planner.engine.entities.KBI;
import com.unifocus.framework.daterange.DateRange;

import java.util.Collection;
import java.util.List;

public interface EnvStatDAO {
   List<EnvStat> getEnvStatsByKBI(Collection<KBI> kbis, DateRange dateRange);
}
