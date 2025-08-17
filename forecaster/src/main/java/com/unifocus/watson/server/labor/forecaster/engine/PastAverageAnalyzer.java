package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

/**
 * This class implements the PastAverage calculation process.
 */
public class PastAverageAnalyzer {

   public PastAverageAnalyzer(int kbiID,
                              int numberDataPoints,
                              KBIReaderWriter kbiReaderWriter,
                              KBIList kbiList) throws KBIComputeException, DataAccessException {

      this.kbiID = kbiID;
      this.numberDataPoints = numberDataPoints;
      this.kbiReaderWriter = kbiReaderWriter;
      this.kbiList = kbiList;
   }

   public Double calculate(TDate date) throws DataAccessException, KBIComputeException, InvalidDateException {

      Double result = null;

      KBI kbi = kbiList.getKBI(kbiID);
      int seasonID = findSeasonID(date);
      int environmentID = findEnvironmentID(kbi.getId(), date, false);

      if (seasonID != 0) {
         result = calculateSeasonal(date, seasonID, environmentID);
      }
      else if (environmentID != 0) {
         result = calculateEnvironmental(date, environmentID);
      }
      else {
         result = calculateNormal(date);
      }

      return result;
   }

   /**
    * Perform a non-environmental and non-seasonal calculation.
    */
   private Double calculateNormal(TDate date) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBIReaderWriter kbiReader = kbiReaderWriter;
      int daysOut = kbiReaderWriter.getProperty().getDaysOut() + 7;
      KBI kbi = kbiList.getKBI(kbiID);

      double total = 0.0;
      int count = 0;
      int i = 1;
      TDate statDate = new TDate(date, -daysOut);

      while (count < numberDataPoints && i < MAX_WEEKS) {
         // if the date is an globalEnvironment then skip this data
         if (isGlobalEnvironment(statDate)) {
            i++;
            statDate = new TDate(statDate, -7);
            continue;
         }

         // if the date is an environment then skip this data
         if (findEnvironmentID(kbi.getId(), statDate, true) != 0) {
            i++;
            statDate = new TDate(statDate, -7);
            continue;
         }

         // if the date is a season then skip this data
         if (findSeasonID(statDate) != 0) {
            i++;
            statDate = new TDate(statDate, -7);
            continue;
         }

         // read the kbi value
         Double value = readKBIValue(kbi, statDate, kbiReader);

         // only count the value if it is not null
         if (value != null) {
            total += value.doubleValue();
            count++;
         }

         i++;
         statDate = new TDate(statDate, -7);
      }

      // return the average
      if (total != 0.0 && count != 0) {
         return new Double(total / count);
      }

      return new Double(0.0);
   }

   /**
    * Perform an environmental calculation.
    */
   private Double calculateEnvironmental(TDate date, int environmentID) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBIReaderWriter kbiReader = kbiReaderWriter;
      int daysOut = kbiReaderWriter.getProperty().getDaysOut() + 7;
      KBI kbi = kbiList.getKBI(kbiID);

      double total = 0.0;
      int count = 0;
      int i = 1;
      int daysBack = -7;
      TDate statDate = new TDate(date, -daysOut);

      if (ignoreEnvironmentDOW(environmentID)) {
         daysBack = -1;
      }

      while (count < numberDataPoints && i < MAX_WEEKS) {
         // only count the data if the date is not an globalEnvironment and the date and kbi have the specified environment
         if (!isGlobalEnvironment(statDate) && hasEnvironmentID(kbi.getId(), statDate, environmentID)) {
            // read the kbi value
            Double value = readKBIValue(kbi, statDate, kbiReader);

            // only count the value if it is not null
            if (value != null) {
               total += value.doubleValue();
               count++;
            }
         }

         i++;
         statDate = new TDate(statDate, daysBack);
      }

      // return the average
      if (total != 0.0 && count != 0) {
         return new Double(total / count);
      }

      return new Double(0.0);
   }

   /**
    * Perform a seasonal calculation.
    */
   private Double calculateSeasonal(TDate date, int seasonID, int environmentID) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBIReaderWriter kbiReader = kbiReaderWriter;
      int daysOut = kbiReaderWriter.getProperty().getDaysOut() + 7;
      KBI kbi = kbiList.getKBI(kbiID);

      double total = 0.0;
      int count = 0;
      int i = 1;
      int daysBack = -7;
      TDate statDate = new TDate(date, -daysOut);

      //if environmental and ignore Day of Week go back 1 day at a time
      if (environmentID != 0 && ignoreEnvironmentDOW(environmentID)) {
         daysBack = -1;
      }

      while (count < numberDataPoints && i < MAX_WEEKS) {
         // only count the data if the date is not an globalEnvironment and is in the same season and has the same environment
         if (!isGlobalEnvironment(statDate) && findSeasonID(statDate) == seasonID && hasEnvironmentID(kbi.getId(), statDate, environmentID)) {
            // read the kbi value
            Double value = readKBIValue(kbi, statDate, kbiReader);

            // only count the value if it is not null
            if (value != null) {
               total += value.doubleValue();
               count++;
            }

         }

         i++;
         statDate = new TDate(statDate, daysBack);
      }

      // return the average
      if (total != 0.0 && count != 0) {
         return new Double(total / count);
      }

      return new Double(0.0);
   }

   /**
    * Check the globalEnvironment table to see if the date falls inside of an globalEnvironment.
    */
   private boolean isGlobalEnvironment(TDate date) throws DataAccessException {

      boolean result = false;

      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         LaborKBIReaderWriter fstKBIReader = (LaborKBIReaderWriter)kbiReaderWriter;

         result = fstKBIReader.isGlobalEnvironment(date);
      }

      return result;
   }

   /**
    * Check the EnvStat table to see of the kbi has an environment for the specified date.
    */
   private int findEnvironmentID(int kbiID, TDate date, boolean actualEnv) throws DataAccessException {

      int result = 0;

      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         LaborKBIReaderWriter fstKBIReader = (LaborKBIReaderWriter)kbiReaderWriter;

         result = fstKBIReader.findEnvironmentID(kbiID, date, actualEnv);
      }

      return result;
   }

   /**
    * Check the EnvStat table to see of the kbi has the specified environment for the specified date.
    */
   private boolean hasEnvironmentID(int kbiID, TDate date, int environmentID) throws DataAccessException {

      boolean result = false;

      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         LaborKBIReaderWriter fstKBIReader = (LaborKBIReaderWriter)kbiReaderWriter;

         result = fstKBIReader.hasEnvironmentID(kbiID, date, environmentID);
      }

      return result;
   }

   /**
    * Check the environment table and determine go back 7 days (false) or 1 day (true)
    *
    * @param environmentID
    * @return true if go back 1 day
    * @throws DataAccessException
    */
   private boolean ignoreEnvironmentDOW(int environmentID) throws DataAccessException {

      boolean result = false;

      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         LaborKBIReaderWriter fstKBIReader = (LaborKBIReaderWriter)kbiReaderWriter;

         result = fstKBIReader.ignoreEnvironmentDOW(environmentID);
      }

      return result;
   }

   /**
    * Check the SeasonPeriod table to see of the kbi is in a season for the specified date.
    */
   private int findSeasonID(TDate date) throws DataAccessException {

      int result = 0;

      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         LaborKBIReaderWriter fstKBIReader = (LaborKBIReaderWriter)kbiReaderWriter;

         result = fstKBIReader.findSeasonID(date);
      }

      return result;
   }

   private Double readKBIValue(KBI kbi, TDate statDate, KBIReaderWriter kbiReader) throws DataAccessException, KBIComputeException, InvalidDateException {

      Double value;

      // if we are being run from inside forecaster then cast the readerWriter
      // to a ForecastKBIReaderWriter object and use the appropriate methods
      // from there to read the data
      if (kbiReader instanceof LaborKBIReaderWriter) {
         LaborKBIReaderWriter fstKBIReader = (LaborKBIReaderWriter)kbiReader;

         KBIStatData statData = fstKBIReader.readKBIStatData(kbi, statDate);

         value = statData.getActValue();

         if (value == null) {
            value = fstKBIReader.readKBIOverrideValue(kbi, statDate);
         }

         if (value == null) {
            value = statData.getAdjValue();
         }

         if (value == null) {
            value = statData.getEstValue();
         }
      }
      else {
         value = kbiReader.readKBIValue(kbi, statDate, null);
      }

      return value;
   }

   private int numberDataPoints;
   private int kbiID;
   private KBIReaderWriter kbiReaderWriter;
   private KBIList kbiList;

   private static final int MAX_WEEKS = 106;
}
