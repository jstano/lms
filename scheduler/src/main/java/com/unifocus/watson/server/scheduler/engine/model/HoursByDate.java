package com.unifocus.watson.server.scheduler.engine.model;

import com.unifocus.tbx.core.daterange.DateRange;
import org.joda.time.LocalDate;

import java.util.HashMap;
import java.util.Map;

public class HoursByDate {

   private final Map<LocalDate, Double> hoursByDateMap = new HashMap<LocalDate, Double>();

   public double getHoursForDate(LocalDate date) {

      Double hoursForDate = hoursByDateMap.get(date);

      if (hoursForDate != null) {
         return hoursForDate;
      }

      return 0.0;
   }

   public void setHoursForDate(LocalDate date, double hours) {

      hoursByDateMap.put(date, hours);
   }

   public void addHoursToDate(LocalDate date, double hours) {

      Double hoursForDate = hoursByDateMap.get(date);

      if (hoursForDate != null) {
         hoursByDateMap.put(date, hoursForDate + hours);
      }
      else {
         hoursByDateMap.put(date, hours);
      }
   }

   public void subtractHoursFromDate(LocalDate date, double hours) {

      Double hoursForDate = hoursByDateMap.get(date);

      if (hoursForDate != null) {
         hoursByDateMap.put(date, hoursForDate - hours);
      }
      else {
         hoursByDateMap.put(date, -hours);
      }
   }

   public double sumHoursForDateRange(DateRange dateRange) {

      double totalHours = 0.0;

      for (LocalDate date : dateRange) {

         Double valueForDate = hoursByDateMap.get(date);

         if (valueForDate != null) {
            totalHours += hoursByDateMap.get(date);
         }
      }

      return totalHours;
   }
}
