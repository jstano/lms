package com.stano.planner.engine.workcontent.utlities;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.FilterableSpreadStandard;
import com.stano.planner.engine.entities.SpreadStandard;
import com.stano.planner.engine.entities.SpreadStandardRange;
import com.stano.planner.engine.main.PlannerModel;
import java.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
public class SpreadStandardDetailFilter {

   public FilterableSpreadStandard getSpreadStandardDetail(int value,
                                                           PlannerModel plannerModel,
                                                           LocalDate date,
                                                           SpreadStandard spreadStandard) {

      FilterableSpreadStandard spreadStandardDetail = null;

      Environment environment = plannerModel.getEnvironmentData().getEnvironmentForKBIAndDate(spreadStandard.getKbi(), date);

      if (environment != null) {
         spreadStandardDetail = findShiftRelatedStandardValue(spreadStandard, environment, value);
      }

      if (spreadStandardDetail == null) {
         environment = plannerModel.getEnvironments().getEnvironmentForDate(date);

         spreadStandardDetail = findShiftRelatedStandardValue(spreadStandard, environment, value);
      }

      return spreadStandardDetail;
   }

   private FilterableSpreadStandard findShiftRelatedStandardValue(SpreadStandard spreadStandard,
                                                              Environment environment,
                                                              int kbiValue) {
      for (SpreadStandardRange spreadStandardRange : spreadStandard.getSpreadStandardRanges()) {
         if (spreadStandardRange.containsValue(kbiValue)) {
            for (FilterableSpreadStandard spreadStandardDetail : spreadStandardRange.getSpreadStandardsForFilter()) {
               if (environment.getId() == spreadStandardDetail.getEnvironment().getId()) {
                  return spreadStandardDetail;
               }
            }
         }
      }

      return null;
   }
}
