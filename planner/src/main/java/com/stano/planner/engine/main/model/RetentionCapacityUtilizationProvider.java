package com.stano.planner.engine.main.model;

import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.RevenueCenter;
import com.stano.planner.engine.entities.RevenueCenterPeriod;
import com.stano.planner.engine.entities.RevenueCenterPeriodDay;
import com.stano.planner.engine.entities.RevenueCenterPeriodStandardSet;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.util.TimeUtil;
import com.unifocus.framework.datetimerange.DateTimeRange;
import com.unifocus.framework.numbers.Numbers;
import org.joda.time.DateTimeConstants;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class RetentionCapacityUtilizationProvider {

   private static final double PERCENT_CONVERSION_FACTOR = 100.0;

   public RetentionCapacityUtilization findRetentionCapacityUtilization(PlannerModel plannerModel,
                                                                        KBI kbi,
                                                                        LocalDate shiftDate,
                                                                        LocalTime time) {

      DayOfWeek shiftDayOfWeek = shiftDate.getDayOfWeek();
      LocalDateTime shiftDateTime = shiftDate.atTime(time);

      for (RevenueCenter revenueCenter : plannerModel.getForecastStructure().getRevenueCenters()) {
         for (RevenueCenterPeriod revenueCenterPeriod : revenueCenter.getRevenueCenterPeriods()) {
            if (revenueCenterPeriod.getKbi().getId() == kbi.getId()) {
               for (RevenueCenterPeriodStandardSet revenueCenterPeriodStandardSet : revenueCenterPeriod.getRevenuePeriodStandardSetsForStandardSet(plannerModel.getStandardSet().getId())) {
                  RetentionCapacityUtilization result = findFromRevenueCenterPeriodStandardSet(revenueCenterPeriodStandardSet,
                                                                                               shiftDate,
                                                                                               shiftDateTime,
                                                                                               shiftDayOfWeek);
                  if (result != null) {
                     return result;
                  }
               }
            }
         }
      }
      return null;
   }

   private RetentionCapacityUtilization findFromRevenueCenterPeriodStandardSet(RevenueCenterPeriodStandardSet revenueCenterPeriodStandardSet,
                                                                               LocalDate shiftDate,
                                                                               LocalDateTime shiftDateTime,
                                                                               DayOfWeek shiftDayOfWeek) {

      for (RevenueCenterPeriodDay revenueCenterPeriodDay : revenueCenterPeriodStandardSet.getDays()) {
         if (revenueCenterPeriodDay.getDayOfWeek() == shiftDayOfWeek) {
            DateTimeRange dateTimeRange = revenueCenterPeriodDay.toDateTimeRange(shiftDate);
            if (dateTimeRange != null && dateTimeRange.containsDateTimeExclusiveOfEndDateTime(shiftDateTime)) {
               return createRetentionCapacityUtilization(revenueCenterPeriodDay);
            }
         }
      }
      return null;
   }

   private RetentionCapacityUtilization createRetentionCapacityUtilization(RevenueCenterPeriodDay revenueCenterPeriodDay) {

      LocalTime retention = revenueCenterPeriodDay.getRetention();
      int capacity = revenueCenterPeriodDay.getCapacity();
      double utilization = revenueCenterPeriodDay.getUtilization();

      if (retention != null) {
         return new RetentionCapacityUtilization(Numbers.roundRawHours((double)TimeUtil.getMilliSeconds(retention) / (double)DateTimeConstants.MILLIS_PER_HOUR),
                                                 capacity,
                                                 utilization / PERCENT_CONVERSION_FACTOR);
      }
      return null;
   }
}
