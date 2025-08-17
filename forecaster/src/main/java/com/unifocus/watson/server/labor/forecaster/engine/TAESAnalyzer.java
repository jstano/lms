package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.framework.datetime.DateTimeConstants;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.daterange.ArbitraryDateRange;
import com.unifocus.tbx.core.daterange.DateRange;
import org.joda.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class TAESAnalyzer {

   private static final int MAX_NUMBER_OF_WEEKS_TO_ROLL_TREND_FORWARD = 9;
   private static final int NUMBER_OF_DATA_POINTS = 15;

   private final int kbiId;
   private final KBIReaderWriter kbiReaderWriter;
   private final int propertyId;

   public TAESAnalyzer(int kbiId,
                       KBIReaderWriter kbiReaderWriter,
                       int propertyId) {

      this.kbiId = kbiId;
      this.kbiReaderWriter = kbiReaderWriter;
      this.propertyId = propertyId;
   }

   public Double calculate(TDate requestedDate) {

      if (!(kbiReaderWriter instanceof LaborKBIReaderWriter)) {
         return null;
      }

      int environmentID = findEnvironmentID(kbiId, requestedDate);
      List<LocalDate> excludedDates = getExcludedGlobablEnvironmentDates(propertyId, requestedDate);
      List<KBIStatActual> kbiStatActuals = getActuals(requestedDate, propertyId, environmentID, excludedDates);

      if (kbiStatActuals.isEmpty()) {
         return null;
      }
      List<Integer> actualValues = kbiStatActuals.stream().map(KBIStatActual::getActualValue).collect(Collectors.toList());
      Optional<TDate> mostRecentDate = kbiStatActuals.stream().map(KBIStatActual::getStatDate).max(TDate::compare);
      Integer result = adjustResultForFutureDates(new TAESCalculator(actualValues, kbiReaderWriter, kbiId, requestedDate).calculate(),
                                        mostRecentDate.get(),
                                        requestedDate);
      return result == null ? null : result.doubleValue();
   }

   private List<KBIStatActual> getActuals(TDate date, int propertyId, int environmentID, List<LocalDate> excludedDates) {

      List<KBIStatActual> actuals;
      if (environmentID == 0) {
         actuals = ((LaborKBIReaderWriter)kbiReaderWriter).findActValuesWithNoEnvironment(propertyId,
                                                                                          kbiId,
                                                                                          NUMBER_OF_DATA_POINTS,
                                                                                          date,
                                                                                          excludedDates);
      }
      else {
         boolean environmentIsIgnoreDOW = ((LaborKBIReaderWriter)kbiReaderWriter).ignoreEnvironmentDOW(environmentID);
         if (environmentIsIgnoreDOW) {
            actuals = ((LaborKBIReaderWriter)kbiReaderWriter).findActValuesWithEnvironmentIgnoringDayOfWeek(propertyId,
                                                                                                            kbiId,
                                                                                                            NUMBER_OF_DATA_POINTS,
                                                                                                            environmentID,
                                                                                                            date,
                                                                                                            excludedDates);
         }
         else {
            actuals = ((LaborKBIReaderWriter)kbiReaderWriter).findActValuesWithEnvironmentMatchingDayOfWeek(propertyId,
                                                                                                            kbiId,
                                                                                                            NUMBER_OF_DATA_POINTS,
                                                                                                            environmentID,
                                                                                                            date,
                                                                                                            excludedDates);
         }

         if (actuals.size() < NUMBER_OF_DATA_POINTS) {
            int remainingDataPoints = NUMBER_OF_DATA_POINTS - actuals.size();
            actuals.addAll(((LaborKBIReaderWriter)kbiReaderWriter).findActValuesWithNoEnvironment(propertyId,
                                                                                                  kbiId,
                                                                                                  remainingDataPoints,
                                                                                                  date,
                                                                                                  excludedDates));
         }
      }
      return actuals;
   }

   /**
    * Check the EnvStat table to see of the kbi has an environment for the specified requestedDate.
    */
   private int findEnvironmentID(int kbiID, TDate date) {

      return ((LaborKBIReaderWriter)kbiReaderWriter).findEnvironmentID(kbiID, date, false);
   }

   private List<LocalDate> getExcludedGlobablEnvironmentDates(int propertyId, TDate calculationDate) {

      List<LocalDate> excludedDates = new ArrayList<>();
      List<DateRange> globalDateRanges = ((LaborKBIReaderWriter)kbiReaderWriter).getGlobalEnvironmentRangesThatStartPriorToGivenDateForPropertyId(
         calculationDate,
         propertyId);

      for (DateRange dateRange : globalDateRanges) {
         excludedDates.addAll(dateRange.getDates());
      }
      return excludedDates;
   }

   private Integer adjustResultForFutureDates(TAESResult taesResult, TDate mostRecentActualsDate, TDate requestedDate) {
         if (taesResult == null) {
            return null;
         }
      if (mostRecentActualsDate.addDays(DateTimeConstants.DAYS_PER_WEEK).isOnOrAfter(requestedDate)) {
         return taesResult.getForecast();
      }
      int intervalWeeks = (int)Math.ceil((ArbitraryDateRange.of(mostRecentActualsDate.toLocalDate(), requestedDate.toLocalDate())
                                            .getNumberOfDaysInRange() -1) / (double)DateTimeConstants.DAYS_PER_WEEK);
      if (intervalWeeks > MAX_NUMBER_OF_WEEKS_TO_ROLL_TREND_FORWARD) {
         intervalWeeks = MAX_NUMBER_OF_WEEKS_TO_ROLL_TREND_FORWARD;
      }
      int result = taesResult.getForecast() + (taesResult.getTrend() * (intervalWeeks - 1));

      if (((LaborKBIReaderWriter)kbiReaderWriter).shouldLogTAESCalculation() ||
          result < 0) {
         writeLogDetails(requestedDate, taesResult, result, intervalWeeks, mostRecentActualsDate);
      }
      return result >= 0 ? result : null;
   }

   private void writeLogDetails(TDate requestDate, TAESResult taesResult, int finalForecast, int intervalWeeks, TDate mostRecentDate) {

      String calculationData = "Date of most Recent Actual Data Points: " + mostRecentDate.toString() +
                               ", TAES Forecast: " + taesResult.getForecast() +
                               ", Final Forecast: " + finalForecast +
                               ", Trend: " + taesResult.getTrend() +
                               ", Interval Weeks: " + intervalWeeks;

      ((LaborKBIReaderWriter)kbiReaderWriter).insertTAESCalculationLog(kbiId, requestDate, calculationData);
   }
}
