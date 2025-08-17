package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;

import java.util.List;

public class RowData {

   public int count;
   public double[] dataset;
   public double weight;

   private TDate minDate;
   private KBIReaderWriter kbiReaderWriter;
   private KBI kbi;

   public RowData(KBIReaderWriter kbiReaderWriter, KBI kbi) {

      this.kbiReaderWriter = kbiReaderWriter;
      this.kbi = kbi;

      count = 0;
      dataset = new double[RegressionAnalyzer.MAXCOL - 2];

      for (int i = 0; i < dataset.length; i++) {
         dataset[i] = 0.0;
      }
   }

   // This is used to create a RowData object from the residuals

   public RowData(double[] array) {

      count = array.length;
      dataset = new double[array.length];

      for (int i = 0; i < array.length; i++) {
         dataset[i] = array[i];
      }
   }

   // This function takes a sampling of KBIStat values once a current date has been found that
   // has a matching Season and Environment and is not an GlobalEnvironment.

   public int loadDependentData(TDate date, List dateEnvIDList) throws DataAccessException, KBIComputeException {

      int daysOut = kbiReaderWriter.getProperty().getDaysOut() + 7;

      TDate currentDate = new TDate(date, -daysOut);

      int fstEnvID = ((DateEnvIDPair)dateEnvIDList.get(0)).getEnvID();
      int seasonID = 0;
      int daysBack = -7;

      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         ((LaborKBIReaderWriter)kbiReaderWriter).findSeasonID(date);
      }

      TDate limitDate = findDBLimitDate();

      if (fstEnvID != 0 && ((LaborKBIReaderWriter)kbiReaderWriter).ignoreEnvironmentDOW(fstEnvID)) {
         daysBack = -1;
      }

      for (int i = 0; i < (RegressionAnalyzer.MAXCOL - 2); i++) {
        /*check that current date is within the limit date for that KBI
         if not mark the remaining part of the dateEnvIDList as not valid
         and break out of the for loop.*/
         if (currentDate.isBefore(limitDate)) {
            while (i < RegressionAnalyzer.MAXCOL - 2) {
               ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
               i++;
            }

            break;
         }

         /**go back a week at a time until the season and environments are the same as the
          forecast date and where the current date is not an globalEnvironment.*/

         boolean noData = false;

         int findSeasonID = 0;
         int findEnvID = 0;
         boolean findGlobalEnvironment = false;
         if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
            findSeasonID = ((LaborKBIReaderWriter)kbiReaderWriter).findSeasonID(currentDate);
            findEnvID = ((LaborKBIReaderWriter)kbiReaderWriter).findEnvironmentID(kbi.id, currentDate, true);
            findGlobalEnvironment = ((LaborKBIReaderWriter)kbiReaderWriter).isGlobalEnvironment(currentDate);
         }

         while ((seasonID != findSeasonID) || (fstEnvID != findEnvID) || findGlobalEnvironment)      //while not same type of data go back another week
         {
            currentDate = new TDate(currentDate, daysBack);

            if (currentDate.isBefore(limitDate)) {
               while (i < RegressionAnalyzer.MAXCOL - 2) {
                  ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
                  i++;
               }
               noData = true;
               break;                              //break out of while
            }

            findSeasonID = 0;
            findEnvID = 0;
            findGlobalEnvironment = false;

            if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
               findSeasonID = ((LaborKBIReaderWriter)kbiReaderWriter).findSeasonID(currentDate);
               findEnvID = ((LaborKBIReaderWriter)kbiReaderWriter).findEnvironmentID(kbi.id, currentDate, true);
               findGlobalEnvironment = ((LaborKBIReaderWriter)kbiReaderWriter).isGlobalEnvironment(currentDate);
            }
         }

         if (noData) {
            break;                                 //break out of outer for loop
         }


         // If a value exists in the KBIStat table for that KBI actual value for current date
         // The value is placed in the appropriate place in the current array and the
         // count for the current array is incremented

         Double value = readKBIValue(kbi, currentDate, null);

         if (value == null)      //if current value is null not used
         {
            ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
            currentDate = new TDate(currentDate, daysBack);
            continue;
         }

         double tempVal = value.doubleValue();

         if (tempVal == 0.0)                        // if current value is 0.0 not used
         {
            ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
            currentDate = new TDate(currentDate, daysBack);
            continue;
         }

         dataset[i] = tempVal;
         ((DateEnvIDPair)dateEnvIDList.get(i)).setDate(new TDate(currentDate));
         currentDate = new TDate(currentDate, daysBack);

         count++;
      }

      return count;
   }

   /*This is a more simplified version of the loadData code that is for the
   independent related KBIs that simply takes the dates where the dependent
   array has appropriate values and matches the envID or is 0. The seasons
   are already established in the dependent array.*/
   public int loadIndependentData(List dateEnvIDList, KBIStatType type) throws DataAccessException, KBIComputeException {

      int count = 0;

      int fstEnvID = ((DateEnvIDPair)dateEnvIDList.get(0)).getEnvID();

      TDate limitDate = findDBLimitDate();

      for (int i = 0; i < (RegressionAnalyzer.MAXCOL - 2); i++) {
         if (((DateEnvIDPair)dateEnvIDList.get(i)).isValid()) {
            TDate currentDate = ((DateEnvIDPair)dateEnvIDList.get(i)).getDate();

            /*check that current date is within the limit date for that KBI
            if not mark the remaining part of the dateEnvIDList as not valid
            and break out of the for loop.*/
            if (currentDate.isBefore(limitDate)) {
               while (i < RegressionAnalyzer.MAXCOL - 2) {
                  ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
                  i++;
               }

               break;
            }

            int envID = 0;

            if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
               envID = ((LaborKBIReaderWriter)kbiReaderWriter).findEnvironmentID(kbi.id, currentDate, true);
            }

            if (envID != fstEnvID && envID != 0) {
               ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
               continue;
            }

            // If a value exists in the KBIStat table for that KBI actual value for current date
            // The value is placed in the appropriate place in the current array and the
            // count for the current array is incremented

            Double value = readKBIValue(kbi, currentDate, type);

            if (value == null)      //if current value is null not used
            {
               ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
               continue;
            }

            double tempVal = value.doubleValue();

            if (tempVal == 0.0)                        // if current value is 0.0 not used
            {
               ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
               continue;
            }

            dataset[i] = tempVal;

            count++;
         }

      }// end outer for loop

      return count;
   }

   public KBI getKBI() {

      return kbi;
   }

   private Double readKBIValue(KBI kbi, TDate statDate, KBIStatType statType) throws DataAccessException, KBIComputeException {

      Double value = null;

      // if we are being run from inside forecaster then cast the readerWriter
      // to a ForecastKBIReaderWriter object and use the appropriate methods
      // from there to read the data
      KBIStatData statData = kbiReaderWriter.readKBIStatData(kbi, statDate);

      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         if (statType == null) {
            value = statData.getActValue();

            if (value == null) {
               value = statData.getAdjValue();
            }

            if (value == null) {
               value = statData.getEstValue();
            }
         }

         else {
            value = statData.getValue(statType);
         }
      }
      else {
         value = statData.getFstValue();
      }

      return value;
   }

   private TDate findDBLimitDate() throws DataAccessException {

      TDate result = null;

      TRecordset limitRS = null;

      if (minDate != null) {
         return minDate;
      }

      try {
         limitRS = new TRecordset(kbiReaderWriter.getConnection(),
                                  "select min(StatDate) as MinDate from KBIStat where KBIID = " + kbi.id + " and PropertyID = " + kbiReaderWriter.getProperty().getId());

         if (limitRS.next()) {
            result = limitRS.getDate("MinDate");
         }
      }
      finally {
         if (limitRS != null) {
            limitRS.close();
         }
      }

      if (result == null) {
         result = TDate.currentDate();
      }

      minDate = result;

      return result;
   }
}
