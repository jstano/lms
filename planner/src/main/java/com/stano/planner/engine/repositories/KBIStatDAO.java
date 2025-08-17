package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.KBIStat;
import com.unifocus.framework.daterange.DateRange;

import java.util.Collection;
import java.util.List;

public interface KBIStatDAO {
   List<KBIStat> getKBIStatsByKBI(Collection<KBI> kbis, DateRange dateRange);
}
