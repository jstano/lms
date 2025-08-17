package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.rms.budgeting.util.StandardSetUtil;
import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.TDatePeriod;
import com.unifocus.tbx.db.Connection;
import com.unifocus.watson.labor.data.FNYPeriod;
import com.unifocus.watson.labor.data.impl.sql.FNYPeriodsSqlImpl;
import com.unifocus.watson.server.spring.WatsonServerContext;
import com.unifocus.watson.shared.IWatsonData;
import com.unifocus.watson.shared.data.Property;

import java.util.List;

/**
 * This class is used to read and write data for kbis.
 */
public abstract class KBIReaderWriter {

   private IWatsonData watsonData;
   private TDatePeriod datePeriod;
   private KBIMode kbiMode;
   private Connection connection;
   private FNYPeriodsSqlImpl fnyPeriodsSql;
   private int standardSetId;
   private int kbiSetId;

   public KBIReaderWriter(IWatsonData watsonData, Connection connection, TDatePeriod datePeriod, KBIMode kbiMode, int standardSetId) throws DataAccessException {

      this.watsonData = watsonData;
      this.datePeriod = datePeriod;
      this.kbiMode = kbiMode;
      this.connection = connection;
      this.fnyPeriodsSql = new FNYPeriodsSqlImpl(watsonData);
      this.standardSetId = standardSetId;
   }

   public KBIReaderWriter(IWatsonData watsonData, Connection connection, TDatePeriod datePeriod, KBIMode kbiMode, int standardSetId, int kbiSetId) throws DataAccessException {

      this.watsonData = watsonData;
      this.datePeriod = datePeriod;
      this.kbiMode = kbiMode;
      this.connection = connection;
      this.fnyPeriodsSql = new FNYPeriodsSqlImpl(watsonData);
      this.standardSetId = standardSetId;
      this.kbiSetId = kbiSetId;
   }

   /**
    * Performs any required cleanup.
    */
   public void close() throws DataAccessException {

   }

   /**
    * Read the value for the kbi and date. This method should call the
    * computeValue method of the kbi if the value is not available.
    */
   public abstract Double readKBIValue(KBI kbi, TDate date, KBIStatType valueType) throws KBIComputeException, DataAccessException, InvalidDateException;

   /**
    * Read the value for the kbi and date. This method should call the
    * computeValue method of the kbi if the value is not available.
    */
   public abstract KBIStatData readKBIStatData(KBI kbi, TDate date) throws KBIComputeException, DataAccessException;

   /**
    * Read the value for the kbi and date. This method should call the
    * computeValue method of the kbi if the value is not available.
    */
   public abstract Double readKBIOverrideValue(KBI kbi, TDate date) throws KBIComputeException, DataAccessException;

   /**
    * Store the value for the specified kbi and date.
    */
   public abstract void writeKBIValue(KBI kbi, TDate date, Double value, KBIStatType valueType) throws DataAccessException;

   /**
    * Load the KBI Percents for the Percent of Base KBI.
    *
    * @throws DataAccessException
    */
   public abstract List loadKBIPercents(KBI kbi) throws DataAccessException;

   /**
    * Compute the value for input kbis.
    *
    * @param kbi
    * @param date
    * @return
    * @throws DataAccessException
    */
   public Double computeInputKBI(InputKBI kbi, TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException {

      Double result = null;

      KBIStatData statData = readKBIStatData(kbi, date);

      if (statData != null) {
         result = statData.getValue(valueType);
      }

      if (result == null) {
         result = new Double(0.0);
      }

      return result;
   }

   /**
    * Compute the value for statistical kbis.
    *
    * @param kbi
    * @param date
    * @return
    * @throws DataAccessException
    */
   public Double computeStatisticalKBI(StatisticalKBI kbi, TDate date) throws DataAccessException, KBIComputeException, InvalidDateException {

      StatisticalKBIAnalyzer analyzer = kbi.getAnalyzer();

      return analyzer.calculate(date);
   }

   /**
    * Compute the value for calculated kbis.
    *
    * @param kbi
    * @param date
    * @return
    * @throws DataAccessException
    */
   public Double computeCalculatedKBI(CalculatedKBI kbi, TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBIFormula formula = kbi.getFormula();

      return formula.calculate(date, valueType);
   }

   /**
    * Compute the value for percent of base kbis.
    *
    * @param kbi
    * @param date
    * @return
    * @throws DataAccessException
    */
   public Double computePercentOfBaseKBI(PercentOfBaseKBI kbi, TDate date) throws DataAccessException, KBIComputeException, InvalidDateException {

      PercentOfBaseKBIAnalyzer analyzer = kbi.getAnalyzer(date.year());

      //this code finds the date's periodNo with regard to the Property's financial year configuration
      //in order to pass in the correct periodNo to determine the secondary percents to be used
      int numPeriods = watsonData.getProperty().getFinancialYearType().getPeriodCount();

      int periodNo = 0;

      FNYPeriod periods = fnyPeriodsSql.getFNYPeriod(date);
      if (periods == null) {
         return 0d;
      }


      for (int p = 0; p < numPeriods; p++) {
         if (date.isGreaterOrEqual(periods.getStartDate(p)) && date.isLessOrEqual(periods.getEndDate(p))) {
            periodNo = p;
            break;
         }
      }

      return analyzer.computeValue(date, periodNo);
   }

   public void checkPeriodForDate(TDate date, KBI kbi) throws InvalidDateException {
      FNYPeriod period = fnyPeriodsSql.getFNYPeriod(date);

      if (period == null) {
         throw new InvalidDateException(date.toLocalDate().toString(), kbi.getCode(), "Missing financial periods for date:" + date.toLocalDate().toString() + " and code: " + kbi.getCode());
      }
   }

   /**
    * Get the associated watsonData object.
    */
   public IWatsonData getWatsonData() {

      return watsonData;
   }

   /**
    * Get the associated property object.
    */
   public Property getProperty() throws DataAccessException {

      return watsonData.getProperty();
   }

   /**
    * Return the TDatePeriod object.
    */
   public TDatePeriod getDates() {

      return datePeriod;
   }

   /**
    * Return the KBIMode.
    *
    * @return
    */
   public KBIMode getKBIMode() {

      return kbiMode;
   }

   /**
    * Return the connection object.
    */
   public Connection getConnection() {

      return connection;
   }

   public int getStandardSetId() {
      return standardSetId;
   }

   public int getKbiSetId() {
      return kbiSetId;
   }
}
