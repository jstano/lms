package com.stano.planner.engine.workcontent.utlities;

import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.ShiftRelatedRange;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.ShiftRelatedStandardValue;
import com.stano.planner.engine.main.PlannerModel;
import java.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * This class takes a ShiftRelatedStandard object in and finds the correct ShiftRelatedStandardValue
 * based on the kbiValue as applied to the from and to volumes. It also checks for records that are
 * tied to a operational environment and use those values before using the standard day of week
 * environment.
 */
@Component
public class ShiftRelatedStandardValueFilter {

   public ShiftRelatedStandardValue getShiftRelatedStandardValue(int kbiValue,
                                                                 PlannerModel plannerModel,
                                                                 LocalDate date,
                                                                 ShiftRelatedStandard shiftRelatedStandard) {

      ShiftRelatedStandardValue shiftRelatedStandardValue = null;

      Environment environment = plannerModel.getEnvironmentData().getEnvironmentForKBIAndDate(shiftRelatedStandard.getKbi(), date);

      if (environment != null) {
         shiftRelatedStandardValue = findShiftRelatedStandardValue(shiftRelatedStandard, environment, kbiValue);
      }

      if (shiftRelatedStandardValue == null) {
         environment = plannerModel.getEnvironments().getEnvironmentForDate(date);

         shiftRelatedStandardValue = findShiftRelatedStandardValue(shiftRelatedStandard, environment, kbiValue);
      }

      return shiftRelatedStandardValue;
   }

   private ShiftRelatedStandardValue findShiftRelatedStandardValue(ShiftRelatedStandard shiftRelatedStandard,
                                                                   Environment environment,
                                                                   int kbiValue) {

      for (ShiftRelatedRange range : shiftRelatedStandard.getShiftRelatedRanges()) {

         if (range.containsValue(kbiValue)) {

            for (ShiftRelatedStandardValue shiftRelatedStandardValue : range.getShiftRelatedStandardValues()) {

               if (shiftRelatedStandardValue.getEnvironment().getId() == environment.getId()) {
                  return shiftRelatedStandardValue;
               }
            }
         }
      }

      return null;
   }
}
