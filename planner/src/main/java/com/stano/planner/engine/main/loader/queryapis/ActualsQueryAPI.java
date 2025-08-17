package com.stano.planner.engine.main.loader.queryapis;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ActualsQueryAPI {
   Map<LocalDate, Integer> getActualValueForKBIAndDates(int id, int kbiId, List<LocalDate> dates);
}
