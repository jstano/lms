package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.ShareWithSchedule;

import java.util.Collection;
import java.util.List;

public interface ShareWithScheduleDAO {
   List<ShareWithSchedule> findAll();

   List<ShareWithSchedule> findByJobIds(Collection<Assignment> jobs);
}
