package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.TDouble;
import com.unifocus.watson.shared.IWatsonData;
import com.unifocus.watson.shared.data.Property;

import java.util.ArrayList;
import java.util.List;

public class RegressionAnalyzer {

   public static final int MAXSAM = 13;
   public static final int MAXCOL = 15;

   /**
    * Create a KBIStatisticalAnalyzer object with the specified related kbis. The
    * relatedKBIList contains StatRelatedKBI objects.
    */
   public RegressionAnalyzer(KBIReaderWriter kbiReaderWriter, KBIList kbiList, KBI kbi, List relatedKBIList) {

      this.kbiReaderWriter = kbiReaderWriter;
      this.kbiList = kbiList;
      this.kbi = kbi;
      this.relatedKBIList = relatedKBIList;
   }

   /**
    * Perform the statistical analysis for the specified date.
    */
   public Double calculate(TDate date) throws KBIComputeException, DataAccessException, InvalidDateException {

      double fcstVal = 0.0;
      double rVal = 0.0;

      double value = 0.0;
      double range = 0.0;
      double mean = 0.0;

      double yPrime = 0.0;
      double xPrime = 0.0;

      double curCoeff = 0.0;
      double curSum = 0.0;

      int envID = 0;
      if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
         envID = ((LaborKBIReaderWriter)kbiReaderWriter).findEnvironmentID(kbi.id, date, false);
      }

      List dateEnvIDList = new ArrayList();

      for (int i = 0; i < MAXCOL - 2; i++) {
         dateEnvIDList.add(new DateEnvIDPair(envID));
      }

      int numRelated = relatedKBIList.size();

      boolean[] useInd;

      if (kbi.isRoomsKBI()) {
         useInd = new boolean[numRelated + 1];
      }
      else {
         useInd = new boolean[numRelated];
      }

      boolean outOfRange = false;

      RowData dependent = new RowData(kbiReaderWriter, kbi);
      RStats rStat = new RStats();
      Stats stats = null;
      RowData resids = null;

      double[] independents;
      double[] coefficients;
      double[] coefStandError;
      double[] yEstimates;
      double[] residuals;
      double[] means;
      double[] sumxy;
      double[] sumx2;

      int numInd = 0;
      int indCount = 0;
      int numObjects = 0;
      int maxObjects = 0;

      indVars = new ArrayList();

      for (int i = 0; i < useInd.length; i++) {
         useInd[i] = false;
      }

      if (kbi.isRoomsKBI) {
         indCount = 1;
      }

      StatRelatedKBI statRelatedKBI = null;

      // Counts the number of related KBIs that are Independent
      for (int i = 0; i < relatedKBIList.size(); i++) {
         statRelatedKBI = (StatRelatedKBI)relatedKBIList.get(i);

         if (statRelatedKBI.getOpType() == StatOpType.INDEPENDENT) {
            indCount++;
         }
      }

      //configuration error
      if (indCount == 0) {
         return null;
      }


      // Returns the number of elements in the dataset of the RowData object(dependents) of itself

      numObjects = dependent.loadDependentData(date, dateEnvIDList);

      numInd = 0;

      // If this is a rooms KBI then load the RowData object into the zeroith element of the indVars array
      // Update the vector array, and get the estimated KBIStat value and place it in the weight element of the
      // Row data dataset array. Increment numInd

      if (kbi.isRoomsKBI) {
         RowData roomIndependent = new RowData(kbiReaderWriter, kbi);
         numObjects = roomIndependent.loadIndependentData(dateEnvIDList, KBIStatType.ESTIMATED);
         indVars.add(roomIndependent);

         if (numObjects > indCount) {
            useInd[0] = true;
         }
         else {
            useInd[0] = false;
         }

         KBIStatData statData = kbiReaderWriter.readKBIStatData(kbi, date);

         if (statData != null && statData.getEstValue() != null) {
            fcstVal = statData.getEstValue().doubleValue();
         }

         ((RowData)indVars.get(numInd)).weight = fcstVal;

         numInd++;
      }

      KBI relatedKBI = null;

      // This loops through the related KBIs and loads a RowData object for each
      for (int i = 0; i < relatedKBIList.size(); i++) {
         statRelatedKBI = (StatRelatedKBI)relatedKBIList.get(i);

         // if it is not an Independent - look at next KBI skips loading it into the indVar array
         if (statRelatedKBI.getOpType() != StatOpType.INDEPENDENT) {
            continue;
         }

         relatedKBI = kbiList.getKBI(statRelatedKBI.getKBIID());

         RowData relatedData = new RowData(kbiReaderWriter, relatedKBI);
         numObjects = relatedData.loadIndependentData(dateEnvIDList, null);
         indVars.add(relatedData);

         if (numObjects > indCount) {
            useInd[numInd] = true;

            value = 0.0;

            if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
               if (((LaborKBIReaderWriter)kbiReaderWriter).getMode() == ForecastMode.ACTUAL) {
                  Double statValue;

                  if (relatedKBI.getId() == kbi.getId()) {
                     KBIStatData statData = kbiReaderWriter.readKBIStatData(kbi, date);

                     statValue = statData.getActValue();
                  }
                  else {
                     statValue = kbiReaderWriter.readKBIValue(relatedKBI, date, KBIStatType.ACTUAL);
                  }

                  if (statValue != null) {
                     value = statValue.doubleValue();
                  }
               }
               else {
                  Double statValue;

                  if (relatedKBI.getId() == kbi.getId()) {
                     statValue = kbiReaderWriter.readKBIOverrideValue(kbi, date);

                     if (statValue == null) {
                        KBIStatData statData = kbiReaderWriter.readKBIStatData(kbi, date);

                        statValue = statData.getAdjValue();

                        if (statValue == null) {
                           statValue = statData.getEstValue();
                        }
                     }
                  }
                  else {
                     statValue = kbiReaderWriter.readKBIOverrideValue(kbi, date);

                     if (statValue == null) {
                        statValue = kbiReaderWriter.readKBIValue(relatedKBI, date, KBIStatType.ADJUSTED);

                        if (statValue == null &&
                            (!(relatedKBI instanceof StatisticalKBI) || relatedKBI instanceof StatisticalKBI && !((StatisticalKBI)relatedKBI).isTAESKBI(date))) {
                           statValue = kbiReaderWriter.readKBIValue(relatedKBI, date, KBIStatType.ESTIMATED);
                        }
                     }
                  }

                  if (statValue != null) {
                     value = statValue.doubleValue();
                  }
               }
            }
            else {
               Double statValue = null;

               if (relatedKBI.getId() == kbi.getId()) {
                  KBIStatData statData = kbiReaderWriter.readKBIStatData(kbi, date);

                  statValue = statData.getFstValue();

               }
               else {
                  statValue = kbiReaderWriter.readKBIValue(relatedKBI, date, KBIStatType.FORECASTED);

                  if (statValue == null) {
                     statValue = ((LaborKBIReaderWriter)kbiReaderWriter).readKBIValue(relatedKBI, date, KBIStatType.ESTIMATED);
                  }
               }

               if (statValue != null) {
                  value = statValue.doubleValue();
               }
            }

            ((RowData)indVars.get(numInd)).weight = value;

            numInd++;
         }
      }

      //Compresses the dependent and independent arrays. Then sets maxObjects to the number of elements in
      //each of the arrays. All arrays now the same size based on the vectors array which is reset throughout
      // all the loads to the smallest value returned by load.

      // Will repeat this loop if there are residuals outside of the 98% capture of 4 * stdDeviation
      // The compression of the arrays will be done based on the new vectors array based on range
      // excluding the outlyers

      do {
         numObjects = 0;
         for (int i = 0; i < MAXSAM; i++) {
            if (((DateEnvIDPair)dateEnvIDList.get(i)).isValid()) {
               dependent.dataset[numObjects] = dependent.dataset[i];
               for (int j = 0; j < numInd; j++) {
                  if (useInd[j]) {
                     ((RowData)indVars.get(j)).dataset[numObjects] = ((RowData)indVars.get(j)).dataset[i];
                  }
               }
               numObjects++;
            }
         }

         maxObjects = numObjects;

//needs a log message - not enough data

         if (numObjects < numInd) {
            return null;
         }

         //Loads all the indVar datasets into the independents array

         independents = new double[maxObjects * numInd];

         for (int i = 0; i < maxObjects; i++) {
            for (int j = 0; j < numInd; j++) {
               independents[i * numInd + j] = ((RowData)indVars.get(j)).dataset[i];
            }
         }

         coefficients = new double[numInd + 1];
         coefStandError = new double[numInd + 1];
         yEstimates = new double[maxObjects];
         residuals = new double[maxObjects];

         rStat.multiRegress(independents, dependent, numInd, maxObjects, coefficients, yEstimates, residuals, coefStandError);

         // looking at the correlation .999 tight correlation same direction .001 tight correlation opposite directions

         if ((rStat.regError == 1) || (rStat.rSqrValue < 0.001) || (rStat.rSqrValue > 0.999)) {
            return null;
         }

         if (!outOfRange) {
            stats = new Stats();

            resids = new RowData(residuals);

            stats.summarizeStats(resids);

            // looking at the linear fit and removing outlying data > 4 std deviations

            range = stats.stdDeviation * 4.0;                  // 98% of data should fit within 4 standard deviations on x from y

            for (int i = 0; i < MAXSAM - 2; i++)                // set all vector values to false
            {
               ((DateEnvIDPair)dateEnvIDList.get(i)).setValid(false);
            }

            for (int j = 0; j < maxObjects; j++) {
               if (resids.dataset[j] < 0)                            // if residual is negative change to positive value
               {
                  resids.dataset[j] *= -1;
               }

               if (resids.dataset[j] < range)                        // if within range, set that vector to true
               {
                  ((DateEnvIDPair)dateEnvIDList.get(j)).setValid(true);
               }
               else {
                  outOfRange = true;
               }
            }
         }

         for (int k = 0; k < maxObjects; k++)                // residuals all set to negative values !?
         {
            resids.dataset[k] *= -1;
         }

         if (!outOfRange && (rStat.durbin(resids) != 0)) {
            // First Difference Procedure

            if ((rStat.dw * rStat.dw) < rStat.rSqrValue) {
               break;
            }

            mean = 0.0;

            means = new double[numInd];
            sumxy = new double[numInd];
            sumx2 = new double[numInd];

            for (int i = maxObjects - 2; i >= 0; i--) {
               mean += dependent.dataset[i];

               //calculate y'
               yPrime = dependent.dataset[i + 1] - dependent.dataset[i];

               for (int n = 0; n < numInd; n++) {
                  means[n] += ((RowData)indVars.get(n)).dataset[i];

                  //calculate x' for each x
                  xPrime = ((RowData)indVars.get(n)).dataset[i + 1] - ((RowData)indVars.get(n)).dataset[i];

                  //calculate sum x' squared for each x
                  sumx2[n] += Math.pow(xPrime, 2.0);

                  //calculate sum x'y' for each x
                  sumxy[n] += xPrime * yPrime;
               }
            }

            //calculate B0 = Mean of y (dependents data)
            coefficients[0] = mean / (maxObjects - 1);

            for (int n = 0; n < numInd; n++) {
               //calculate Bn = sum x[n]' y' / sum x[n]
               coefficients[n + 1] = sumxy[n] / sumx2[n];

               //calculate B0 -= (Bn - mean(x[n]))
               coefficients[0] -= coefficients[n + 1] * (means[n] / (maxObjects - 1));
            }

            outOfRange = false;                                      // not sure why - must be false to get into
            // this if condition
         }//end if
      }
      while (outOfRange);

      rVal = fcstVal;
      fcstVal = coefficients[0];

      int i = 0;
      int n = 0;

      // useInd is only set when there is an independent related KBI that has enough data. This loop would
      // appear to ignore the Add or Subtract operation type related KBI's if the current useInd[n] value is false

      while (n < numInd) {
         if (useInd[n]) {
            curCoeff = coefficients[n + 1];                             // the zeroith value would be for the dependent
            curSum = ((RowData)indVars.get(n)).weight;                // estimated value for that related KBI for that date

            while (i < relatedKBIList.size() && (((StatRelatedKBI)relatedKBIList.get(i)).getOpType() == StatOpType.ADD || ((StatRelatedKBI)relatedKBIList
                                                                                                                                              .get(i))
                                                                                                                             .getOpType() == StatOpType.SUBTRACT)) {
               value = 0.0;

               statRelatedKBI = (StatRelatedKBI)relatedKBIList.get(i);

               if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
                  if (statRelatedKBI.getKBIID() == kbi.getId()) {
                     Double result = kbiReaderWriter.readKBIOverrideValue(kbi, date);

                     if (result != null) {
                        value = result;
                     }
                     else {
                        KBIStatData statData = kbiReaderWriter.readKBIStatData(kbiList.getKBI(statRelatedKBI.getKBIID()), date);

                        if (statData != null && statData.getEstValue() != null) {
                           value = statData.getEstValue().doubleValue();
                        }
                     }
                  }
                  else {
                     Double statValue = kbiReaderWriter.readKBIValue(kbiList.getKBI(statRelatedKBI.getKBIID()), date, KBIStatType.ESTIMATED);

                     if (statValue != null) {
                        value = statValue.doubleValue();
                     }
                  }
               }
               else {
                  Double statValue;

                  statValue = kbiReaderWriter.readKBIOverrideValue(kbi, date);

                  if (statValue == null) {
                     if (relatedKBI.getId() == kbi.getId()) {
                        KBIStatData statData = kbiReaderWriter.readKBIStatData(kbi, date);

                        statValue = statData.getFstValue();
                     }
                     else {
                        statValue = kbiReaderWriter.readKBIValue(relatedKBI, date, KBIStatType.FORECASTED);

                        if (statValue == null) {
                           statValue = kbiReaderWriter.readKBIValue(relatedKBI, date, KBIStatType.ESTIMATED);
                        }
                     }
                  }

                  if (statValue != null) {
                     value = statValue.doubleValue();
                  }
               }

               if (((StatRelatedKBI)relatedKBIList.get(i)).getOpType() == StatOpType.ADD) {
                  curSum += value;
               }
               else {
                  curSum -= value;
               }

               i++;
            }

            if (curCoeff != 0.0) {
               fcstVal += curCoeff * curSum;
            }
         }
         else {
            while (i < relatedKBIList.size() && (((StatRelatedKBI)relatedKBIList.get(i)).getOpType() == StatOpType.ADD || ((StatRelatedKBI)relatedKBIList
                                                                                                                                              .get(i))
                                                                                                                             .getOpType() == StatOpType.SUBTRACT)) {
               i++;
            }
            if (i >= numRelated) {
               break;
            }
         }

         if (i < relatedKBIList.size()) {
            if (((StatRelatedKBI)relatedKBIList.get(i)).getOpType() == StatOpType.INDEPENDENT) {
               n++;
            }
            else {
               break;
            }
         }
         else {
            break;
         }
      }

      int evaluate = (int)fcstVal;

      if ((fcstVal > 0.0) && (evaluate > 0)) {
         rVal = fcstVal;
      }

      return new Double(TDouble.round(rVal));
   }

   /**
    * Get the attached KBIReaderWriter object.
    */
   public KBIReaderWriter getKBIReaderWriter() {

      return kbiReaderWriter;
   }

   /**
    * Get the attached KBIList object.
    */
   public KBIList getKBIList() {

      return kbiList;
   }

   /**
    * Get the associated watsonData object.
    */
   public IWatsonData getWatsonData() {

      return kbiReaderWriter.getWatsonData();
   }

   /**
    * Get the associated property object.
    */
   public Property getProperty() throws DataAccessException {

      return kbiReaderWriter.getProperty();
   }

   /**
    * Get the kbi that we are performing statistical analysis on.
    */
   public KBI getKBI() {

      return kbi;
   }

   /**
    * Get the list of kbis that are used during the analysis.
    */
   public List getRelatedKBIList() {

      return relatedKBIList;
   }

   private KBIReaderWriter kbiReaderWriter;
   private KBIList kbiList;
   private KBI kbi;
   private List relatedKBIList;

   private List indVars;
   private List samples;
}
