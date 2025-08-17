package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.framework.jdbc.datasource.DriverType;
import com.unifocus.framework.servicecorrelation.CorrelationIdHolder;
import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TCore;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.TDatePeriod;
import com.unifocus.tbx.core.TDouble;
import com.unifocus.tbx.core.TPair;
import com.unifocus.tbx.core.TTriple;
import com.unifocus.tbx.core.daterange.ArbitraryDateRange;
import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.db.SQLException;
import com.unifocus.tbx.db.TInsertCommand;
import com.unifocus.tbx.db.TQuery;
import com.unifocus.tbx.db.TRecordset;
import com.unifocus.tbx.db.TUpdateCommand;
import com.unifocus.watson.shared.IWatsonData;
import org.joda.time.DateTimeZone;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * This class is used to read and write data from / to the KBIStat table
 */
public class LaborKBIReaderWriter extends KBIReaderWriter {

   private ForecastMode forecastMode;
   private KBIStatType defaultStatType;
   private Map kbiValueMap = new HashMap(); // KBIDateKey,KBIStatData
   private Map<TPair<Integer, TDate>, TTriple<Integer, Integer, Integer>> environmentMap;
   private List<TPair<TDate, TDate>> globalEnvironmentRanges;
   private List<DateRange> globalEnvDateRangesPriorToDate;
   private List<TTriple<Integer, TDate, TDate>> seasonList;

   private TQuery kbiStatQuery;
   private TQuery kbiExistsQuery;
   private TQuery kbiOverrideQuery;
   private TInsertCommand insertCommand;
   private TInsertCommand taesLogInsertCommand;
   private TUpdateCommand updateCommand;
   private String correlationId;

   private TQuery envIgnoreDOWQuery;

   public LaborKBIReaderWriter(IWatsonData watsonData, Connection connection, TDatePeriod datePeriod, ForecastMode forecastMode, int standardSetId) throws DataAccessException {

      super(watsonData, connection, datePeriod, KBIMode.LABOR, standardSetId);

      this.forecastMode = forecastMode;

      if (forecastMode == ForecastMode.ROOMS || forecastMode == ForecastMode.REVENUE) {
         defaultStatType = KBIStatType.ADJUSTED;
      }
      else if (forecastMode == ForecastMode.ACTUAL) {
         defaultStatType = KBIStatType.ACTUAL;
      }
      else if (forecastMode == ForecastMode.UPDATE_SYS) {
         defaultStatType = KBIStatType.FORECASTED;
      }
      else if (forecastMode == ForecastMode.UPDATE_FST) {
         defaultStatType = KBIStatType.ADJUSTED;
      }
      else if (forecastMode == ForecastMode.UPDATE_ACT) {
         defaultStatType = KBIStatType.ACTUAL;
      }

      correlationId = CorrelationIdHolder.getId();
   }

   public void close() throws DataAccessException {

      if (kbiStatQuery != null) {
         kbiStatQuery.close();
      }

      if (kbiExistsQuery != null) {
         kbiExistsQuery.close();
      }

      if (insertCommand != null) {
         insertCommand.close();
      }

      if (updateCommand != null) {
         updateCommand.close();
      }

      if (envIgnoreDOWQuery != null) {
         envIgnoreDOWQuery.close();
      }

      super.close();
   }

   /**
    * Read the value for the kbi and date using the specified stat type. If the
    * kbi,date combination is in the cache then return the value from the cache;
    * otherwise compute the value and return the result of the computation.
    */
   public Double readKBIValue(KBI kbi, TDate date, KBIStatType statType) throws KBIComputeException, DataAccessException, InvalidDateException {

      Double result = null;

      if (statType == null) {
         statType = defaultStatType;
      }

      // get the KBIStatData object from the cache
      KBIStatData statData = getKBIStatData(kbi, date);

      // if the KBIStatData object was found in the cache then return the proper value
      // otherwise tell the kbi to calculate itself and save the result
      if (statData != null) {
         result = statData.getValue(statType);
      }
      else {
         if (forecastMode == ForecastMode.UPDATE_SYS) {
            if (kbi.isEditableKBI() || date.isBefore(getDates().getStartDate())) {
               statData = readKBIStatData(kbi, date);

               result = statData.getFstValue();
            }
         }
         else if (forecastMode == ForecastMode.UPDATE_FST) {
            if (kbi.isEditableKBI() || date.isBefore(getDates().getStartDate())) {
               statData = readKBIStatData(kbi, date);

               result = statData.getAdjValue();
            }
         }
         else if (forecastMode == ForecastMode.UPDATE_ACT) {
            if (kbi.isEditableKBI() || kbi instanceof StatisticalKBI) {
               statData = readKBIStatData(kbi, date);

               if (statData.getActValue() == null) {
                  statData.setActValue(new Double(0.0));
               }

               result = statData.getActValue();
            }
         }
         else if (forecastMode == ForecastMode.REVENUE) {
            if (kbi.isRoomsKBI() || date.isBefore(getDates().getStartDate())) {
               statData = readKBIStatData(kbi, date);

               result = statData.getAdjValue();
            }
         }
         else if (forecastMode == ForecastMode.ROOMS) {
            if (date.isBefore(getDates().getStartDate())) {
               statData = readKBIStatData(kbi, date);

               result = statData.getAdjValue();
            }
         }
         else if (forecastMode == ForecastMode.ACTUAL) {
            if (date.isBefore(getDates().getStartDate())) {
               statData = readKBIStatData(kbi, date);

               result = statData.getActValue();
            }
         }
      }

      // if the kbi is not open then set the result to 0
      if (!kbi.isOpen(date)) {
         result = new Double(0.0);
      }

      // calculate the value if needed
      if (result == null) {
         if (statType == KBIStatType.ACTUAL && kbi.getKBIType() == KBIType.STATISTICAL) {
            result = new Double(0.0);
         }
         else {
            result = kbi.computeValue(date, statType);
         }

         writeKBIValue(kbi, date, result, statType);
      }

      return result;
   }

   /**
    * Load the KBI Percents for the Percent of Base KBI.
    *
    * @throws DataAccessException
    */
   public List loadKBIPercents(KBI kbi) throws DataAccessException {

      List percents = new ArrayList();

      TRecordset percentRS = null;

      Connection connection = getWatsonData().getConnection();

      try {
         percentRS = new TRecordset(connection, " SELECT KBI.ID AS KBIID, KBIConfigPercentOfBase.*" +
                                                " FROM KBI" +
                                                "    JOIN KBIConfigPercentOfBase ON KBIConfigPercentOfBase.KBIConfigID = " + kbi.getKbiConfigId() +
                                                "       AND KBIConfigPercentOfBase.Mode = " + TCore.quoteSQLString(getKBIMode().getCode()) +
                                                " WHERE KBI.ID = " + kbi.getId() +
                                                " ORDER BY KBIConfigPercentOfBase.PeriodNo");

         while (percentRS.next()) {
            KBIPercent percent = new KBIPercent(percentRS.getInt("KBIID"), percentRS.getInt("PeriodNo"));

            percent.setPercent(0, percentRS.getDouble("SunPercent"));
            percent.setPercent(1, percentRS.getDouble("MonPercent"));
            percent.setPercent(2, percentRS.getDouble("TuePercent"));
            percent.setPercent(3, percentRS.getDouble("WedPercent"));
            percent.setPercent(4, percentRS.getDouble("ThuPercent"));
            percent.setPercent(5, percentRS.getDouble("FriPercent"));
            percent.setPercent(6, percentRS.getDouble("SatPercent"));

            percents.add(percent);
         }

         //if there are no records for the working budget
         if (percents.size() == 0) {
            for (int p = 1; p <= getWatsonData().getProperty().getFinancialYearType().getPeriodCount(); p++) {
               percents.add(new KBIPercent(kbi.getId(), p));
            }
         }
      }
      finally {
         if (percentRS != null) {
            percentRS.close();
         }

         getWatsonData().releaseConnection(connection);
      }

      return percents;
   }

   /**
    * Store the value for the specified kbi, date, and statType.
    * This method does the actual writing of the data to the database.
    */
   public void writeKBIValue(KBI kbi, TDate date, Double value, KBIStatType statType) throws DataAccessException {

      if (statType == null) {
         statType = defaultStatType;
      }

      KBIStatData statData = getKBIStatData(kbi, date);
      double originalActValue = 0d;

      if (statData != null && statData.getActValue() != null) {
         originalActValue = statData.getActValue();
      }

      if (statData == null) {
         statData = readKBIStatData(kbi, date);
      }

      if (statData == null) {
         statData = new KBIStatData(kbi.getId(), date);
      }

      if (forecastMode == ForecastMode.UPDATE_FST) {
         if (!kbi.isEditableKBI()) {
            statData.setAdjValue(value);
         }
      }
      else if (forecastMode == ForecastMode.UPDATE_SYS) {
         if (!kbi.isEditableKBI()) {
            statData.setFstValue(value);
         }
      }
      else if (forecastMode == ForecastMode.UPDATE_ACT || forecastMode == ForecastMode.ACTUAL) {
         statData.setActValue(value);
      }
      else if (forecastMode == ForecastMode.REVENUE) {
         if (!kbi.isRoomsKBI()) {
            statData.setFstValue(value);
            statData.setAdjValue(value);
         }
      }
      else if (forecastMode == ForecastMode.ROOMS) {
         statData.setFstValue(value);
         statData.setAdjValue(value);
      }

      double newActValue = 0d;
      if (statData != null && statData.getActValue() != null) {
         newActValue = statData.getActValue();
      }

      try {
         if (originalActValue != 0d && newActValue == 0d) {
            if (kbi != null) {
               System.out.println("kbi.getID() = " + kbi.getId());
               System.out.println("kbi.getPropertyID() = " + kbi.getPropertyID());
               System.out.println("kbi.getKBIType() = " + kbi.getKBIType());
            }
            else {
               System.out.println("kbi = null");
            }
            if (statData != null) {
               System.out.println("kbiStatData.getDate() = " + statData.getDate());
            }
            else {
               System.out.println("kbiStatData = null");
            }

            throw new RuntimeException("The KBI Stat Value Was Zeroed Out");
         }
      }
      catch (Exception e) {
         e.printStackTrace();
      }

      writeKBIStatData(statData);
   }

   /**
    * Read the data for the specified kbi and date.
    */
   public KBIStatData readKBIStatData(KBI kbi, TDate date) throws DataAccessException {

      KBIStatData data = getKBIStatData(kbi, date);

      if (data == null) {
         data = new KBIStatData(kbi.getId(), date);

         TQuery kbiStatQuery = getKBIStatQuery();

         kbiStatQuery.clearParameters();
         kbiStatQuery.setInt(1, kbi.getId());
         kbiStatQuery.setDate(2, date);
         kbiStatQuery.setInt(3, getProperty().getId());

         TRecordset kbiStatRS = kbiStatQuery.executeQuery();

         if (kbiStatRS.next()) {
            if (!kbiStatRS.isNull("EstValue")) {
               data.setValue(KBIStatType.ESTIMATED, new Double(TDouble.round(kbiStatRS.getDouble("EstValue"))));
            }

            if (!kbiStatRS.isNull("FstValue")) {
               data.setValue(KBIStatType.FORECASTED, new Double(TDouble.round(kbiStatRS.getDouble("FstValue"))));
            }

            if (!kbiStatRS.isNull("AdjValue")) {
               data.setValue(KBIStatType.ADJUSTED, new Double(TDouble.round(kbiStatRS.getDouble("AdjValue"))));
            }

            if (!kbiStatRS.isNull("ActValue")) {
               data.setValue(KBIStatType.ACTUAL, new Double(TDouble.round(kbiStatRS.getDouble("ActValue"))));
            }
         }

         kbiStatRS.close();

         putKBIStatData(data);
      }

      return data;
   }

   @Override
   public Double readKBIOverrideValue(KBI kbi, TDate date) throws KBIComputeException, DataAccessException {

      if (forecastMode != ForecastMode.UPDATE_ACT && forecastMode != ForecastMode.ACTUAL) {
         TQuery kbiOverrideQuery = getKBIOverrideQuery();

         kbiOverrideQuery.clearParameters();
         kbiOverrideQuery.setInt(1, kbi.id);
         kbiOverrideQuery.setDate(2, date);

         TRecordset kbiOverrideRS = kbiOverrideQuery.executeQuery();

         try {
            if (kbiOverrideRS.next()) {
               return kbiOverrideRS.getDoubleObject("StatValue");
            }

            return null;
         }
         finally {
            kbiOverrideRS.close();
         }
      }

      return null;
   }

   /**
    * Read the data for the specified kbi and date.
    */
   public KBIStatData readKBIStatData(int kbiID, TDate date) throws DataAccessException {

      KBIStatData data = new KBIStatData(kbiID, date);

      TQuery kbiStatQuery = getKBIStatQuery();

      kbiStatQuery.clearParameters();
      kbiStatQuery.setInt(1, kbiID);
      kbiStatQuery.setDate(2, date);
      kbiStatQuery.setInt(3, getProperty().getId());

      TRecordset kbiStatRS = kbiStatQuery.executeQuery();

      if (kbiStatRS.next()) {
         if (!kbiStatRS.isNull("EstValue")) {
            data.setValue(KBIStatType.ESTIMATED, new Double(TDouble.round(kbiStatRS.getDouble("EstValue"))));
         }

         if (!kbiStatRS.isNull("FstValue")) {
            data.setValue(KBIStatType.FORECASTED, new Double(TDouble.round(kbiStatRS.getDouble("FstValue"))));
         }

         if (!kbiStatRS.isNull("AdjValue")) {
            data.setValue(KBIStatType.ADJUSTED, new Double(TDouble.round(kbiStatRS.getDouble("AdjValue"))));
         }

         if (!kbiStatRS.isNull("ActValue")) {
            data.setValue(KBIStatType.ACTUAL, new Double(TDouble.round(kbiStatRS.getDouble("ActValue"))));
         }
      }

      kbiStatRS.close();

      return data;
   }

   /**
    * This method does the actual writing of the data to the database.
    */
   public void writeKBIStatData(KBIStatData data) throws DataAccessException {

      if (recordExists(data.getKBIID(), data.getDate())) {
         TUpdateCommand updateCommand = getUpdateCommand();

         updateCommand.clearParameters();

         if (data.getEstValue() != null) {
            updateCommand.setDouble("EstValue", TDouble.round(data.getEstValue(), 0));
         }
         else {
            updateCommand.setNull("EstValue");
         }

         if (data.getFstValue() != null) {
            updateCommand.setDouble("FstValue", TDouble.round(data.getFstValue(), 0));
         }
         else {
            updateCommand.setNull("FstValue");
         }

         if (data.getAdjValue() != null) {
            updateCommand.setDouble("AdjValue", TDouble.round(data.getAdjValue(), 0));
         }
         else {
            updateCommand.setNull("AdjValue");
         }

         if (data.getActValue() != null) {
            updateCommand.setDouble("ActValue", TDouble.round(data.getActValue(), 0));
         }
         else {
            updateCommand.setNull("ActValue");
         }

         updateCommand.setInt("KBIID", data.getKBIID());
         updateCommand.setDate("StatDate", data.getDate());
         updateCommand.setInt("PropertyID", getWatsonData().getProperty().getId());
         updateCommand.setDateTime("lastDateTimeForecastCalculated", new LocalDateTime(DateTimeZone.UTC));
         updateCommand.executeUpdate();
      }
      else {
         TInsertCommand insertCommand = getInsertCommand();

         insertCommand.clearParameters();
         insertCommand.setInt("PropertyID", getWatsonData().getProperty().getId());
         insertCommand.setInt("KBIID", data.getKBIID());
         insertCommand.setDate("StatDate", data.getDate());

         if (data.getEstValue() != null) {
            insertCommand.setDouble("EstValue", TDouble.round(data.getEstValue(), 0));
         }
         else {
            insertCommand.setNull("EstValue");
         }

         if (data.getFstValue() != null) {
            insertCommand.setDouble("FstValue", TDouble.round(data.getFstValue(), 0));
         }
         else {
            insertCommand.setNull("FstValue");
         }

         if (data.getAdjValue() != null) {
            insertCommand.setDouble("AdjValue", TDouble.round(data.getAdjValue(), 0));
         }
         else {
            insertCommand.setNull("AdjValue");
         }

         if (data.getActValue() != null) {
            insertCommand.setDouble("ActValue", TDouble.round(data.getActValue(), 0));
         }
         else {
            insertCommand.setNull("ActValue");
         }

         insertCommand.setDateTime("lastDateTimeForecastCalculated", new LocalDateTime(DateTimeZone.UTC));
         insertCommand.executeUpdate();
      }

      putKBIStatData(data);
   }

   /**
    * Get the KBIStatData from the cache. Returns null if the data is not in the cache.
    */
   public KBIStatData getKBIStatData(KBI kbi, TDate date) {

      return (KBIStatData)kbiValueMap.get(new KBIDateKey(kbi.getId(), date));
   }

   /**
    * Put the KBIStatData object into the cache.
    */
   public void putKBIStatData(KBIStatData data) {

      kbiValueMap.put(new KBIDateKey(data.getKBIID(), data.getDate()), data);
   }

   /**
    * Compute the value for input kbis.
    *
    * @param kbi
    * @param date
    * @return
    * @throws DataAccessException
    */
   public Double computeInputKBI(InputKBI kbi, TDate date) throws DataAccessException, KBIComputeException {

      Double result = null;

      KBIStatData statData = readKBIStatData(kbi, date);

      if (statData != null) {
         if (forecastMode == ForecastMode.ROOMS || forecastMode == ForecastMode.REVENUE) {
            result = statData.getAdjValue();
         }
         else if (forecastMode == ForecastMode.UPDATE_ACT || forecastMode == ForecastMode.ACTUAL) {
            result = statData.getActValue();
         }
         else {
            result = statData.getAdjValue();
         }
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

      if (forecastMode == ForecastMode.UPDATE_ACT || forecastMode == ForecastMode.ACTUAL) {
         KBIStatData statData = readKBIStatData(kbi, date);

         if (statData != null) {
            return statData.getActValue();
         }

         return new Double(0.0);
      }

      return super.computeStatisticalKBI(kbi, date);
   }

   /**
    * Compute the value for calculated kbis.
    *
    * @param kbi
    * @param date
    * @return
    * @throws DataAccessException
    */
   public Double computeCalculatedKBI(CalculatedKBI kbi, TDate date) throws DataAccessException, KBIComputeException, InvalidDateException {

      Double result = null;

      if (forecastMode == ForecastMode.UPDATE_ACT || forecastMode == ForecastMode.ACTUAL) {
         KBIStatData statData = null;

         if (kbi.isEditableKBI()) {
            statData = readKBIStatData(kbi, date);
         }
         else {
            statData = getKBIStatData(kbi, date);
         }

         if (statData != null) {
            result = statData.getActValue();
         }

         if (result == null && kbi.isEditableKBI()) {
            result = new Double(0.0);
         }
      }

      if (result == null) {
         result = super.computeCalculatedKBI(kbi, date, KBIStatType.FORECASTED);
      }

      return result;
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

      Double result = null;

      if (forecastMode == ForecastMode.UPDATE_ACT || forecastMode == ForecastMode.ACTUAL) {
         KBIStatData statData = null;

         if (kbi.isEditableKBI()) {
            statData = readKBIStatData(kbi, date);
         }
         else {
            statData = getKBIStatData(kbi, date);
         }

         if (statData != null) {
            result = statData.getActValue();
         }

         if (result == null && kbi.isEditableKBI()) {
            result = new Double(0.0);
         }
      }

      if (result == null) {
         result = super.computePercentOfBaseKBI(kbi, date);
      }

      return result;
   }

   /**
    * Get the forecast mode.
    */
   public ForecastMode getMode() {

      return forecastMode;
   }

   public boolean isGlobalEnvironment(TDate date) throws DataAccessException {

      if (globalEnvironmentRanges == null) {
         primeGlobalEnvironmentRangeList();
      }

      for (TPair<TDate, TDate> range : globalEnvironmentRanges) {
         if (date.isBetween(range.getValue1(), range.getValue2())) {
            return true;
         }
      }

      return false;
   }

   private void primeGlobalEnvironmentRangeList() {

      globalEnvironmentRanges = new ArrayList<TPair<TDate, TDate>>();

      TRecordset envRS = null;

      try {
         String sql = "select StartDate, EndDate from GlobalEnvironment where PropertyID = " + getWatsonData().getProperty().getId();
         envRS = new TQuery(getConnection(), sql).executeQuery();

         while (envRS.next()) {
            TPair ranges = new TPair(envRS.getDate("StartDate"), envRS.getDate("EndDate"));
            globalEnvironmentRanges.add(ranges);
         }
      }
      finally {
         if (envRS != null) {
            envRS.close();
         }
      }
   }

   /**
    * Check the EnvStat table to see of the kbi has an environment for the specified date.
    */
   public int findEnvironmentID(int kbiID, TDate date, boolean actualEnv) throws DataAccessException {

      int result = 0;

      if (environmentMap == null) {
         primeEnvironmentMap();
      }

      TPair<Integer, TDate> key = new TPair<Integer, TDate>(kbiID, date);
      TTriple<Integer, Integer, Integer> values = environmentMap.get(key);

      if (values != null) {
         result = actualEnv ? values.getValue1() : values.getValue2();
      }

      return result;
   }

   private void primeEnvironmentMap() {

      environmentMap = new HashMap<TPair<Integer, TDate>, TTriple<Integer, Integer, Integer>>();

      TRecordset envRS = null;

      try {
         String sql = "select * from EnvStat where KBIID in (select ID from KBI where PropertyID = " + getWatsonData().getProperty().getId() + ")";
         envRS = new TQuery(getConnection(), sql).executeQuery();

         while (envRS.next()) {
            TTriple value = new TTriple(envRS.getInt("ActualEnvID"), envRS.getInt("ForecastEnvID"), envRS.getInt("ID"));
            TPair key = new TPair(envRS.getInt("KBIID"), envRS.getDate("EnvDate"));
            environmentMap.put(key, value);
         }
      }
      finally {
         if (envRS != null) {
            envRS.close();
         }
      }
   }

   /**
    * Check the EnvStat table to see of the kbi has the specified environment for the specified date.
    */
   public boolean hasEnvironmentID(int kbiID, TDate date, int environmentID) throws DataAccessException {

      int result = 0;

      if (environmentMap == null) {
         primeEnvironmentMap();
      }

      TPair<Integer, TDate> key = new TPair<Integer, TDate>(kbiID, date);
      TTriple<Integer, Integer, Integer> values = environmentMap.get(key);

      // if an environmentID was specified and we found it then return true
      // if an environmentID was not specified and we did not find any environment then return true
      // otherwise return false
      return (values == null && environmentID == 0) || (values != null && environmentID == values.getValue1());
   }

   /**
    * Check the environment table and determine to go back every 7 days (false) or every day (true)
    *
    * @param environmentID
    * @return true if go back every day, default to false (every 7 days)
    * @throws DataAccessException
    */
   public boolean ignoreEnvironmentDOW(int environmentID) throws DataAccessException {

      boolean result = false;
      TRecordset environmentRS = null;

      try {
         if (envIgnoreDOWQuery == null) {
            envIgnoreDOWQuery = new TQuery(getConnection(), "select IgnoreDOW from Environment where ID = ?");
         }

         envIgnoreDOWQuery.clearParameters();
         envIgnoreDOWQuery.setInt(1, environmentID);

         environmentRS = envIgnoreDOWQuery.executeQuery();

         if (environmentRS.next()) {
            result = environmentRS.getBoolean("IgnoreDOW");
         }
      }
      finally {
         if (environmentRS != null) {
            environmentRS.close();
         }
      }

      return result;
   }

   /**
    * Check the SeasonPeriod table to see of the kbi is in a season for the specified date.
    */
   public int findSeasonID(TDate date) throws DataAccessException {

      if (seasonList == null) {
         primeSeasonMap();
      }

      for (TTriple<Integer, TDate, TDate> season : seasonList) {
         if (date.isBetween(season.getValue2(), season.getValue3())) {
            return season.getValue1();
         }
      }

      return 0;
   }

   public List<DateRange> getGlobalEnvironmentRangesThatStartPriorToGivenDateForPropertyId(TDate date, int propertyId) {

      if (globalEnvDateRangesPriorToDate == null) {
         globalEnvDateRangesPriorToDate = new ArrayList<>();
         TRecordset globalEnvRS = null;
         try {
            String sql = "select StartDate, EndDate from GlobalEnvironment where GlobalEnvironment.PropertyID = " + propertyId +
                         " and GlobalEnvironment.StartDate < '" + date.getSQLString() + "'";

            globalEnvRS = new TQuery(getConnection(), sql).executeQuery();
            while (globalEnvRS.next()) {
               globalEnvDateRangesPriorToDate.add(ArbitraryDateRange.of(globalEnvRS.getDate("StartDate").toLocalDate(),
                                                             globalEnvRS.getDate("EndDate").toLocalDate()));
            }
         }
         finally {
            if (globalEnvRS != null) {
               globalEnvRS.close();
            }
         }
      }
      return globalEnvDateRangesPriorToDate;
   }

   public List<KBIStatActual> findActValuesWithNoEnvironment(int propertyId,
                                                       int kbiId,
                                                       int numberRows,
                                                       TDate priorToDate,
                                                       List<LocalDate> excludedDates) {

      List<KBIStatActual> actualValues = new ArrayList<>();
      TQuery actualValueQuery = null;
      try {
         String excludedDatesString = excludedDates.stream().map(LocalDate::toString).collect(Collectors.joining("','", "'", "'"));
         StringBuilder sql = new StringBuilder();
         sql.append("select top " + numberRows + " ks.statDate, ks.actValue from KBIStat ks" +
                    " left join EnvStat es on ks.KBIID = es.kbiid and ks.StatDate = es.envdate" +
                    " where  ks.PropertyID = " + propertyId +
                    " and ks.KBIID = " + kbiId +
                    " and ks.StatDate < '" + priorToDate.getSQLString() + "'");
         if (DriverType.fromConnection(getConnection().getJDBCConnection()) == DriverType.H2) {
            sql.append(" and DAY_OF_WEEK(statdate) = DAY_OF_WEEK('" + priorToDate.getSQLString() + "')");
         }
         else {
            sql.append(" and datepart(dw, statdate) = datepart(dw, '" + priorToDate.getSQLString() + "')");
         }
         sql.append(" and (es.KBIID is null or (es.KBIID is not null and es.ActualEnvID is null))" +
                    " and ks.actValue is not null" +
                    " and ks.StatDate not in (" + excludedDatesString + ")" +
                    " order by ks.StatDate desc");
         actualValueQuery = new TQuery(getConnection(), sql.toString());
         return getActualsForQuery(actualValueQuery);
      }
      catch (SQLException e) {
         e.printStackTrace();
         return actualValues;
      }
      finally {
         if (actualValueQuery != null) {
            actualValueQuery.close();
         }
      }
   }

   public List<KBIStatActual> findActValuesWithEnvironmentMatchingDayOfWeek(int propertyId,
                                                                      int kbiId,
                                                                      int numberRows,
                                                                      int actEnvironmentId,
                                                                      TDate priorToDate,
                                                                      List<LocalDate> excludedDates) {

      List<KBIStatActual> actualValues = new ArrayList<>();
      TQuery actualValueQuery = null;
      try {
         String excludedDatesString = excludedDates.stream().map(LocalDate::toString).collect(Collectors.joining("','", "'", "'"));
         StringBuilder sql = new StringBuilder();
         sql.append("select top " + numberRows + " ks.actValue, ks.statDate from KBIStat ks" +
                    " left join EnvStat es on ks.KBIID = es.kbiid and ks.StatDate = es.envdate" +
                    " where  ks.PropertyID = " + propertyId +
                    " and ks.KBIID = " + kbiId +
                    " and StatDate < '" + priorToDate.getSQLString() + "'");
         if (DriverType.fromConnection(getConnection().getJDBCConnection()) == DriverType.H2) {
            sql.append(" and DAY_OF_WEEK(statdate) = DAY_OF_WEEK('" + priorToDate.getSQLString() + "')");
         }
         else {
            sql.append(" and datepart(dw, statdate) = datepart(dw, '" + priorToDate.getSQLString() + "')");
         }
         sql.append(" and es.ActualEnvID = " + actEnvironmentId +
                    " and ks.actValue is not null" +
                    " and ks.StatDate not in (" + excludedDatesString + ")" +
                    " order by StatDate desc");
         actualValueQuery = new TQuery(getConnection(), sql.toString());
         return getActualsForQuery(actualValueQuery);
      }
      catch (SQLException e) {
         e.printStackTrace();
         return actualValues;
      }
      finally {
         if (actualValueQuery != null) {
            actualValueQuery.close();
         }
      }
   }

   public List<KBIStatActual> findActValuesWithEnvironmentIgnoringDayOfWeek(int propertyId,
                                                                      int kbiId,
                                                                      int numberRows,
                                                                      int actEnvironmentId,
                                                                      TDate priorToDate,
                                                                      List<LocalDate> excludedDates) {

      List<KBIStatActual> actualValues = new ArrayList<>();
      TQuery actualValueQuery = null;
      try {
         String excludedDatesString = excludedDates.stream().map(LocalDate::toString).collect(Collectors.joining("','", "'", "'"));
         String sql = "select top " + numberRows + " ks.actValue, ks.statDate from KBIStat ks" +
                      " left join EnvStat es on ks.KBIID = es.kbiid and ks.StatDate = es.envdate" +
                      " where  ks.PropertyID = " + propertyId +
                      " and ks.KBIID = " + kbiId +
                      " and StatDate < '" + priorToDate.getSQLString() + "'" +
                      " and es.ActualEnvID = " + actEnvironmentId +
                      " and ks.actValue is not null" +
                      " and ks.StatDate not in (" + excludedDatesString + ")" +
                      " order by StatDate desc";
         actualValueQuery = new TQuery(getConnection(), sql);
         return getActualsForQuery(actualValueQuery);
      }
      finally {
         if (actualValueQuery != null) {
            actualValueQuery.close();
         }
      }
   }

   public boolean shouldLogTAESCalculation() {
      String propertyData = getWatsonData().getProperty().getPropertyData("logTAESCalculations");
      return propertyData != null &&  propertyData.equalsIgnoreCase("true");

   }


   public void insertTAESCalculationLog(int kbiId, TDate statDate, String calculationData) {
      TInsertCommand cmd = getTAESInsertCommand();
      cmd.setString("CorrelationID", correlationId);
      cmd.setDateTime("createdDateTime", new LocalDateTime());
      cmd.setInt("KBIID", kbiId);
      cmd.setDate("StatDate", statDate);
      cmd.setString("CalculationData", calculationData);
      cmd.executeUpdate();

   }
   private void primeSeasonMap() {

      seasonList = new ArrayList<TTriple<Integer, TDate, TDate>>();

      TRecordset seasonRS = null;

      try {
         String sql = "select Season.ID,SeasonPeriod.StartDate,SeasonPeriod.EndDate from Season,SeasonPeriod where Season.ID = SeasonPeriod.SeasonID " +
                      "and Season.PropertyID = " + getProperty().getId();

         seasonRS = new TQuery(getConnection(),sql).executeQuery();

         while (seasonRS.next()) {
            TTriple seasons = new TTriple(seasonRS.getInt("ID"), seasonRS.getDate("StartDate"), seasonRS.getDate("EndDate"));
            seasonList.add(seasons);
         }
      }
      finally {
         if (seasonRS != null) {
            seasonRS.close();
         }
      }
   }

   /**
    * Check if a record exists in the kbistat table for the kbi and date.
    */
   private boolean recordExists(int kbiID, TDate date) throws DataAccessException {

      boolean result = false;

      TQuery kbiStatQuery = getKBIStatExistsQuery();

      kbiStatQuery.clearParameters();
      kbiStatQuery.setInt(1, kbiID);
      kbiStatQuery.setDate(2, date);
      kbiStatQuery.setInt(3, getProperty().getId());

      TRecordset kbiStatRS = null;

      try {
         kbiStatRS = kbiStatQuery.executeQuery();

         result = kbiStatRS.next();
      }
      finally {
         if (kbiStatRS != null) {
            kbiStatRS.close();
         }
      }

      return result;
   }

   /**
    * Return the kbi stat query. It will be created the first time.
    */
   private TQuery getKBIStatQuery() throws DataAccessException {

      if (kbiStatQuery == null) {
         kbiStatQuery = new TQuery(getConnection(), "select EstValue, FstValue, AdjValue, ActValue from KBIStat where KBIID = ? and StatDate = ? and PropertyID = ?");
      }

      return kbiStatQuery;
   }

   private TQuery getKBIStatExistsQuery() throws DataAccessException {

      if (kbiExistsQuery == null) {
         kbiExistsQuery = new TQuery(getConnection(), "select KBIID from KBIStat where KBIID = ? and StatDate = ? and PropertyID = ?");
      }

      return kbiExistsQuery;
   }

   /**
    * Return the kbi stat query. It will be created the first time.
    */
   private TQuery getKBIOverrideQuery() throws DataAccessException {

      if (kbiOverrideQuery == null) {
         kbiOverrideQuery = new TQuery(getConnection(), "select StatValue from KBIStatOverride where KBIID = ? and StatDate = ?");
      }

      return kbiOverrideQuery;
   }

   /**
    * Return the kbi stat insert command. It will be created the first time.
    */
   private TInsertCommand getInsertCommand() throws DataAccessException {

      if (insertCommand == null) {
         insertCommand = new TInsertCommand(getConnection(), "KBIStat", "PropertyID,KBIID,StatDate,EstValue,FstValue,AdjValue,ActValue, lastDateTimeForecastCalculated");
      }

      return insertCommand;
   }

   /**
    * Return the TAESWorkLog insert command. It will be created the first time.
    */
   private TInsertCommand getTAESInsertCommand() throws DataAccessException {

      if (taesLogInsertCommand == null) {
         taesLogInsertCommand = new TInsertCommand(getConnection(), "TAESCalculationLog", "CorrelationId, CreatedDateTime, KBIId," +
                                                                                   " StatDate, CalculationData");
      }

      return taesLogInsertCommand;
   }


   /**
    * Return the kbi stat update fst command. It will be created the first time.
    */
   private TUpdateCommand getUpdateCommand() throws DataAccessException {

      if (updateCommand == null) {
         updateCommand = new TUpdateCommand(getConnection(), "KBIStat", "EstValue,FstValue,AdjValue,ActValue, lastDateTimeForecastCalculated", "KBIID,StatDate,PropertyID");
      }

      return updateCommand;
   }

   private List<KBIStatActual> getActualsForQuery(TQuery actualValueQuery) {

      List<KBIStatActual> actualValues = new ArrayList<>();
      TRecordset actualValueRS = actualValueQuery.executeQuery();
      while (actualValueRS.next()) {
         actualValues.add(new KBIStatActual(actualValueRS.getDate("statDate"),
                                            actualValueRS.getIntObject("ActValue")));
      }
      return actualValues;

   }
}
