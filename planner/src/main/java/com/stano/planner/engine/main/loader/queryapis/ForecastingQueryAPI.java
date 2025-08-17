package com.stano.planner.engine.main.loader.queryapis;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ForecastingQueryAPI {
   Map<LocalDate, Integer> getManagerValueForKBIAndDates(int id, int kbiId, List<LocalDate> dates);
}
