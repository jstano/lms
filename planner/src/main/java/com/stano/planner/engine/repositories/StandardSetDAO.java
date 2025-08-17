package com.stano.planner.engine.repositories;

import com.stano.planner.engine.entities.StandardSet;

import java.util.List;

public interface StandardSetDAO {
   StandardSet findByID(int standardSetID);

   List<StandardSet> findByIDs(List<Integer> standardSetIds);
}
