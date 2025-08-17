package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.TDatePeriod;
import com.unifocus.tbx.core.progress.Progress;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.db.TQuery;
import com.unifocus.tbx.db.TRecordset;
import com.unifocus.watson.server.labor.engine.EngineThread;
import com.unifocus.watson.shared.IWatsonData;

import java.util.Collection;
import java.util.Iterator;

public class ForecastThread extends EngineThread {

   private Connection connection;
   private ForecastMode mode;
   private TDate startDate;
   private TDate endDate;
   private int standardSetId;
   private Collection<Integer> kbiIds;
   private boolean success;
   private KBIList kbiList;
   private KBIReaderWriter kbiReaderWriter;

   public ForecastThread(IWatsonData watsonData, Connection connection, Progress progress, int taskID, ForecastMode mode, TDate startDate, TDate endDate, int standardSetId, Collection<Integer> kbiIds) throws DataAccessException {
      super(watsonData, progress, taskID);
      this.connection = connection;
      this.mode = mode;
      this.startDate = startDate;
      this.endDate = endDate;
      this.standardSetId = standardSetId;
      this.kbiIds = kbiIds;
   }

   public void run() {

      success = false;

      if (mode == ForecastMode.ACTUAL) {
         mode = ForecastMode.UPDATE_ACT;
      }

      try {
         getProgress().setMessage("Loading KBIs");

         kbiReaderWriter = new LaborKBIReaderWriter(getWatsonData(), connection, new TDatePeriod(startDate, endDate), mode, standardSetId);

         kbiList = new KBIList(kbiReaderWriter, getKbiSetIdForStandardSetId(connection, standardSetId));
         kbiList.loadKBIs(getWatsonData(), connection);

         getProgress().setMessage("Processing KBIs");

         processKBIs(startDate, endDate);

         if (mode == ForecastMode.ROOMS) {
            checkMarketSegments(connection, startDate, endDate);
         }
         else if (mode == ForecastMode.REVENUE) {
            checkRevenueCenters(connection, startDate, endDate);
         }

         kbiReaderWriter.close();

         success = true;
      }
      catch (final KBIComputeException x) {
         String message = "Problem calculating the KBI " + x.getKBICode() + ". " + x.getMessage();
         throw new RuntimeException(message);
      }
      catch (Exception x) {
         try {
            if (kbiReaderWriter != null) {
               kbiReaderWriter.close();
            }
         }
         catch (Exception x1) {
            getProgress().propagateException(x1);
         }

         getProgress().propagateException(x);
      }
      finally {
         try {
            fireThreadFinished(success);
         }
         catch (Exception x) {
            getProgress().propagateException(x);
         }
      }
   }

   /**
    * In this function the KBI's are marked and either the RoomsForecast or RevenueCenterForecast KBIs
    * are computed and their values stored in the KBIStat table. The returned value is stored into the
    * FstValue, AdjValue or the Actual value for Calculated Departures KBIs and Dangling KBIs in ACTUAL_MODE.
    */
   private void processKBIs(TDate startDate, TDate endDate) throws KBIComputeException, DataAccessException, InvalidDateException {

      for (TDate date = startDate; date.isOnOrBefore(endDate); date = date.nextDay()) {
         getProgress().setMessage("Processing date " + date);

         if (isInterrupted()) {
            break;
         }

         Iterator<KBI> kbiIterator = kbiList.getKBIIterator();

         while (kbiIterator.hasNext()) {
            if (isInterrupted()) {
               break;
            }

            KBI kbi = kbiIterator.next();

            if (skipIfKbiIsNotSupposedToBeGenerated(kbi)) {
               continue;
            }

            if (mode == ForecastMode.ROOMS && kbi.isRoomsKBI()) {
               processKBI(kbi, date);
            }
            else if (mode == ForecastMode.REVENUE && (kbi.isRevenueCenterKBI() || kbi.isDanglingKBI())) {
               processKBI(kbi, date);
            }
            else if (mode == ForecastMode.UPDATE_SYS && (kbi.getKBIType() == KBIType.CALCULATED || kbi.getKBIType() == KBIType.PERCENT_OF_BASE)) {
               processKBI(kbi, date);
            }
            else if (mode == ForecastMode.UPDATE_FST && (kbi.getKBIType() == KBIType.CALCULATED || kbi.getKBIType() == KBIType.PERCENT_OF_BASE)) {
               processKBI(kbi, date);
            }
            else if (mode == ForecastMode.UPDATE_ACT && (kbi.getKBIType() == KBIType.CALCULATED || kbi.getKBIType() == KBIType.PERCENT_OF_BASE)) {
               processKBI(kbi, date);
            }
            else if (mode == ForecastMode.ACTUAL && kbi.getKBIType() == KBIType.CALCULATED && kbi.getKBIType() == KBIType.CALCULATED) {
               processKBI(kbi, date);
            }
         }
      }
   }

   private boolean skipIfKbiIsNotSupposedToBeGenerated(KBI kbi) {

      return kbiIds != null && !kbiIds.contains(kbi.getId());
   }

   public boolean success() {

      return success;
   }

   /**
    * Perform processing on the specified kbi and date.
    */
   protected void processKBI(KBI kbi, TDate date) throws KBIComputeException, DataAccessException, InvalidDateException {

      // ToDo: Why did we get rid of the setMessage() call here?
      getProgress().ping();

      Double value = kbiReaderWriter.readKBIValue(kbi, date, null);

      kbiReaderWriter.writeKBIValue(kbi, date, value, null);
   }

   private int getKbiSetIdForStandardSetId(Connection connection, int standardSetId) {
      TRecordset recordset = null;
      try {
         recordset = new TRecordset(connection, "SELECT KBISetID FROM StandardSet WHERE ID = " + standardSetId);
         if (recordset.next()) {
            return recordset.getInt("KBISetID");
         }
         else {
            throw new IllegalStateException("Could not determine KBI Set for StandardSet ID " + standardSetId);
         }
      }
      finally {
         if (recordset != null) {
            recordset.close();
         }
      }
   }

   private void checkRevenueCenters(Connection connection, TDate startDate, TDate endDate) throws DataAccessException {

      LaborKBIReaderWriter fstKBIReaderWriter = (LaborKBIReaderWriter)kbiReaderWriter;

      int[] years = new int[3];

      years[1] = getProperty().getPeriodStartDate().year();
      years[0] = years[1] - 1;
      years[2] = years[1] + 1;

      TQuery calendarQuery = new TQuery(connection, "select * from CalendarPlan where ID = ?");
      TQuery calendarDateQuery = new TQuery(connection, "select * from CalendarPlanDate where CalendarPlanID = ?");
      TQuery periodQuery = new TQuery(connection, "SELECT * FROM RevenueCenterPeriodDay WHERE RevenueCenterPeriodStandardSetID = ?");

      TRecordset revCenterRS = new TRecordset(connection, " SELECT RevenueCenterPeriod.KBIID," +
                                                          "        RevenueCenterPeriodStandardSet.ID AS RevenueCenterPeriodStandardSetID," +
                                                          "        RevenueCenterPeriodStandardSet.CalendarPlanID" +
                                                          " FROM RevenueCenter" +
                                                          "    JOIN RevenueCenterPeriod ON RevenueCenterPeriod.RevenueCenterID = RevenueCenter.ID" +
                                                          "    JOIN RevenueCenterPeriodStandardSet ON RevenueCenterPeriodStandardSet.RevenueCenterPeriodID = RevenueCenterPeriod.ID" +
                                                          "       AND RevenueCenterPeriodStandardSet.StandardSetID = " + standardSetId +
                                                          " WHERE RevenueCenter.PropertyID = " + getProperty().getId());

      // Look at the KBIs for each revenue center.
      getProgress().setMessage("Checking Revenue Centers");

      while (revCenterRS.next()) {
         int kbiID = revCenterRS.getInt("KBIID");
         int revenueCenterPeriodStandardSetID = revCenterRS.getInt("RevenueCenterPeriodStandardSetID");
         int calendarPlanID = revCenterRS.getInt("CalendarPlanID");

         if (calendarPlanID != 0) {
            calendarQuery.clearParameters();
            calendarQuery.setInt(1, calendarPlanID);

            TRecordset calendarRS = calendarQuery.executeQuery();

            // Loop through the calendar dates for the KBI's calendar plan and compare the current forecast dates to see if
            // they fall within the calendar dates for that calendar plan and place a 0.0 value into the forecast and adjusted
            // columns in the KBIStat table
            if (calendarRS.next()) {
               boolean[] daysOpen = new boolean[7];

               daysOpen[0] = calendarRS.getBoolean("SunOpen");
               daysOpen[1] = calendarRS.getBoolean("MonOpen");
               daysOpen[2] = calendarRS.getBoolean("TueOpen");
               daysOpen[3] = calendarRS.getBoolean("WedOpen");
               daysOpen[4] = calendarRS.getBoolean("ThuOpen");
               daysOpen[5] = calendarRS.getBoolean("FriOpen");
               daysOpen[6] = calendarRS.getBoolean("SatOpen");

               calendarDateQuery.clearParameters();
               calendarDateQuery.setInt(1, calendarPlanID);

               TRecordset calendarDateRS = calendarDateQuery.executeQuery();

               while (calendarDateRS.next()) {
                  for (TDate date = startDate; date.isOnOrBefore(endDate); date = date.nextDay()) {
                     TDate calStartDate = calendarDateRS.getDate("StartDate");
                     TDate calEndDate = calendarDateRS.getDate("EndDate");
                     int calStartMonth = calStartDate.month();
                     int calStartDay = calStartDate.day();
                     int calEndMonth = calEndDate.month();
                     int calEndDay = calEndDate.day();

                     for (int i = 0; i < years.length; i++) {
                        calStartDate = new TDate(calStartMonth, calStartDay, years[i]);
                        calEndDate = new TDate(calEndMonth, calEndDay, years[i]);

                        if (date.isBetween(calStartDate, calEndDate) && !daysOpen[date.dayOfWeek() - 1]) {
                           fstKBIReaderWriter.writeKBIValue(kbiList.getKBI(kbiID), date, new Double(0.0), KBIStatType.FORECASTED);
                        }
                     }
                  }
               }

               calendarDateRS.close();
            }

            calendarRS.close();
         }

         periodQuery.clearParameters();
         periodQuery.setInt(1, revenueCenterPeriodStandardSetID);

         TRecordset periodRS = periodQuery.executeQuery();

         // Check the RevenueCenterPeriodDay table to see if that revenue center is open for that date. If not open then set the values
         // in the KBIStat table for that date. RCPeriodID has a set of 7 day values associated with it. This loop simply
         // translates the 7 days of values into the corresponding dates of the KBIStat table.
         while (periodRS.next()) {
            int dayNo = periodRS.getInt("DayNo");
            boolean isOpen = periodRS.getBoolean("IsOpen");

            if (!isOpen) {
               for (TDate date = startDate; date.isOnOrBefore(endDate); date = date.nextDay()) {
                  int day = date.dayOfWeek();

                  if (day == dayNo) {
                     fstKBIReaderWriter.writeKBIValue(kbiList.getKBI(kbiID), date, new Double(0.0), KBIStatType.FORECASTED);
                     break;
                  }
               }
            }
         }

         periodRS.close();
      }

      revCenterRS.close();

      calendarDateQuery.close();
      calendarQuery.close();
      periodQuery.close();
   }

   /**
    * This function basically checks for errors in the Market Segment KBIs and resets those values to valid data in the db
    */
   private void checkMarketSegments(Connection connection, TDate startDate, TDate endDate) throws DataAccessException {

      getProgress().setMessage("Checking Market Segments");

      LaborKBIReaderWriter fstKBIReaderWriter = (LaborKBIReaderWriter)kbiReaderWriter;

      TQuery kbiStatQuery = new TQuery(connection, "select FstValue from KBIStat where KBIID = ? and StatDate = ? and PropertyID = ?");
      TQuery kbiOverrideQuery = new TQuery(connection, "select * from KBIStatOverride where KBIID = ? and StatDate = ?");

      TRecordset marketRS = new TRecordset(connection, "select * from MarketSegment where PropertyID = " + getProperty().getId());

      // loop through MarketSegment KBIs, except casino
      while (marketRS.next()) {
         if (!(marketRS.getString("MSTypeCode").equals("CS"))) {
            int roomsKBIID = marketRS.getInt("RoomsKBIID");
            int arrivalsKBIID = marketRS.getInt("ArrivalsKBIID");
            int guestsKBIID = marketRS.getInt("GuestsKBIID");
            int departuresKBIID = marketRS.getInt("DeparturesKBIID");

            KBI roomsKBI = kbiList.getKBI(roomsKBIID);
            KBI arrivalsKBI = arrivalsKBIID > 0 ? kbiList.getKBI(arrivalsKBIID) : null;
            KBI guestsKBI = guestsKBIID > 0 ? kbiList.getKBI(guestsKBIID) : null;
            KBI departuresKBI = departuresKBIID > 0 ? kbiList.getKBI(departuresKBIID) : null;

            // for each day of the current forecast check for error values in db
            for (TDate date = startDate; date.isOnOrBefore(endDate); date = date.nextDay()) {
               TDate yesterday = new TDate(date, -1);

               double rooms = 0.0;
               double yrooms = 0.0;
               double guests = 0.0;
               double arrivals = 0.0;
               double departs = 0.0;

               // read today's rooms
               kbiStatQuery.clearParameters();
               kbiStatQuery.setInt(1, roomsKBIID);
               kbiStatQuery.setDate(2, date);
               kbiStatQuery.setInt(3, getProperty().getId());

               TRecordset kbiStatRS = kbiStatQuery.executeQuery();

               if (kbiStatRS.next()) {
                  rooms = kbiStatRS.getDouble("FstValue");
               }

               kbiStatRS.close();

               // read yesterday's rooms
               kbiOverrideQuery.clearParameters();
               kbiOverrideQuery.setInt(1, roomsKBIID);
               kbiOverrideQuery.setDate(2, yesterday);

               TRecordset kbiOverrideRS = kbiOverrideQuery.executeQuery();

               if (kbiOverrideRS.next()) {
                  yrooms = kbiOverrideRS.getDouble("StatValue");
               }

               kbiOverrideRS.close();

               if (yrooms == 0.0) {
                  kbiStatQuery.clearParameters();
                  kbiStatQuery.setInt(1, roomsKBIID);
                  kbiStatQuery.setDate(2, yesterday);
                  kbiStatQuery.setInt(3, getProperty().getId());

                  kbiStatRS = kbiStatQuery.executeQuery();

                  if (kbiStatRS.next()) {
                     yrooms = kbiStatRS.getInt("FstValue");
                  }

                  kbiStatRS.close();
               }

               // read today's guests
               kbiStatQuery.clearParameters();
               kbiStatQuery.setInt(1, guestsKBIID);
               kbiStatQuery.setDate(2, date);
               kbiStatQuery.setInt(3, getProperty().getId());

               kbiStatRS = kbiStatQuery.executeQuery();

               if (kbiStatRS.next()) {
                  guests = kbiStatRS.getInt("FstValue");
               }

               kbiStatRS.close();

               // read today's arrivals
               kbiStatQuery.clearParameters();
               kbiStatQuery.setInt(1, arrivalsKBIID);
               kbiStatQuery.setDate(2, date);
               kbiStatQuery.setInt(3, getProperty().getId());

               kbiStatRS = kbiStatQuery.executeQuery();

               if (kbiStatRS.next()) {
                  arrivals = kbiStatRS.getInt("FstValue");
               }

               kbiStatRS.close();

               // read today's departures
               kbiStatQuery.clearParameters();
               kbiStatQuery.setInt(1, departuresKBIID);
               kbiStatQuery.setDate(2, date);
               kbiStatQuery.setInt(3, getProperty().getId());

               kbiStatRS = kbiStatQuery.executeQuery();

               if (kbiStatRS.next()) {
                  departs = kbiStatRS.getInt("FstValue");
               }

               kbiStatRS.close();

               // check the rooms and arrivals values and change them in the database
               if (arrivals > rooms) {
                  arrivals = rooms;
                  departs = yrooms - rooms + arrivals;
               }

               if (departs < 0.0) {
                  arrivals += (rooms - yrooms);
                  departs = yrooms - rooms + arrivals;

                  fstKBIReaderWriter.writeKBIValue(roomsKBI, date, new Double(rooms), KBIStatType.FORECASTED);
                  //store(rooms, roomsKBIID, date, false);

                  if (arrivalsKBI != null) {
                     fstKBIReaderWriter.writeKBIValue(arrivalsKBI, date, new Double(arrivals), KBIStatType.FORECASTED);
                  }
                  //store(arrivals, arrivalsKBIID, date, false);
               }

               // check the guests values
               if (guests < rooms && guestsKBI != null) {
                  guests = rooms;

                  fstKBIReaderWriter.writeKBIValue(guestsKBI, date, new Double(guests), KBIStatType.FORECASTED);
                  //store(guests, guestsKBIID, date, false);
               }

               // error value is changed and changes made to db
               if (departuresKBI != null) {
                  fstKBIReaderWriter.writeKBIValue(departuresKBI, date, new Double(departs), KBIStatType.FORECASTED);
                  //store(departs, departuresKBIID, date, false);
               }
            }
         }
      }

      marketRS.close();

      kbiStatQuery.close();
   }
}
