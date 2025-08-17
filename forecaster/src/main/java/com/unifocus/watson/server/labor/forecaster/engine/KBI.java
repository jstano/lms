package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.db.TRecordset;
import com.unifocus.watson.shared.data.Property;

import java.util.HashMap;
import java.util.Map;

public abstract class KBI {

   protected int id;
   protected int propertyID;
   protected String name;
   protected String code;
   protected int unitID;
   protected int kbiConfigId;
   protected KBIType kbiType;
   protected boolean primary;
   protected boolean isRoomsKBI;
   protected boolean isRevenueCenterKBI;
   protected boolean isDeparturesKBI;
   protected Map<Integer, Boolean> daysOpen = new HashMap<>();

   // Transients
   protected KBIReaderWriter kbiReaderWriter;
   protected KBIList kbiList;

   public int getId() {
      return id;
   }

   public int getPropertyID() {
      return propertyID;
   }

   public String getName() {
      return name;
   }

   public String getCode() {
      return code;
   }

   public int getUnitID() {
      return unitID;
   }

   public int getKbiConfigId() {
      return kbiConfigId;
   }

   public KBIType getKBIType() {
      return kbiType;
   }

   public boolean isPrimary() {
      return primary;
   }

   public boolean isRoomsKBI() {
      return isRoomsKBI;
   }

   public boolean isRevenueCenterKBI() {
      return isRevenueCenterKBI;
   }

   public boolean isDanglingKBI() {
      return !isRoomsKBI && !isRevenueCenterKBI;
   }

   public boolean isEditableKBI() {
      return kbiType == KBIType.INPUT || ((isRoomsKBI || isRevenueCenterKBI) && !(this instanceof CalculatedKBI));
   }

   /**
    * Return true if the KBIs value should be generated.
    */
   public boolean isOpen(TDate date) {
      return daysOpen.getOrDefault(date.dayOfWeek(), true);
   }

   public void setKBIReaderWriter(KBIReaderWriter kbiReaderWriter) {
      this.kbiReaderWriter = kbiReaderWriter;
   }

   public void setKBIList(KBIList value) {
      kbiList = value;
   }

   public Property getProperty() throws DataAccessException {
      return kbiReaderWriter.getProperty();
   }

   public abstract Double computeValue(TDate date, KBIStatType statType) throws KBIComputeException, DataAccessException, InvalidDateException;

   protected void load(TRecordset kbiRS) throws DataAccessException {
      id = kbiRS.getInt("kbiID");
      propertyID = kbiRS.getInt("PropertyID");
      name = kbiRS.getString("Name");
      code = kbiRS.getString("Code");
      unitID = kbiRS.getInt("UnitID");
      kbiConfigId = kbiRS.getInt("kbiConfigID");
      primary = kbiRS.getBoolean("IsPrimary");

      if (kbiReaderWriter.getKBIMode() == KBIMode.BUDGET) {
         kbiType = KBIType.getKBIType(kbiRS.getString("BudgetKBITypeCode"));
      }
      else {
         kbiType = KBIType.getKBIType(kbiRS.getString("LaborKBITypeCode"));
      }

      setRoomsFlags(kbiRS.getConnection());
      if (!isRoomsKBI) {
         setRevenueFlags(kbiRS.getConnection(), kbiReaderWriter.getStandardSetId());
      }
   }

   /**
    * Check if the KBI is a rooms kbi and set the rooms and departures flags.
    */
   private void setRoomsFlags(Connection connection) throws DataAccessException {
      isRoomsKBI = false;
      isDeparturesKBI = false;

      String sql = "select case when RoomsKBIID = " + id + " or ArrivalsKBIID = " + id + " or GuestsKBIID = " + id + " or DeparturesKBIID = " +
                   id + " then 'Y' else 'N' end as isRoomsKBI, case when DeparturesKBIID = " + id + " then 'Y' else 'N' end as isDeparturesKBI from " +
                   "MarketSegment where RoomsKBIID = " + id + " or ArrivalsKBIID = " + id + " or GuestsKBIID = " + id + " or DeparturesKBIID = " + id;

      TRecordset marketRS = new TRecordset(connection, sql);

      try {
         if (marketRS.next()) {
            isRoomsKBI = marketRS.getBoolean("isRoomsKBI");
            isDeparturesKBI = marketRS.getBoolean("isDeparturesKBI");
         }
      }
      finally {
         marketRS.close();
      }
   }

   private void setRevenueFlags(Connection connection, int standardSetId) throws DataAccessException {
      isRevenueCenterKBI = false;
      TRecordset periodRS = new TRecordset(connection, "select ID from RevenueCenterPeriod where KBIID = " + id);
      try {
         // There is only ever one RCPeriod for a KBI
         if (periodRS.next()) {
            isRevenueCenterKBI = true;
            int periodID = periodRS.getInt("ID");
            loadDaysOpen(connection, periodID, standardSetId);
         }
      }
      finally {
         periodRS.close();
      }
   }

   private void loadDaysOpen(Connection connection, int periodID, int standardSetId) throws DataAccessException {
      TRecordset periodRS = new TRecordset(connection, " SELECT RevenueCenterPeriodDay.DayNo, RevenueCenterPeriodDay.IsOpen" +
                                                       " FROM RevenueCenterPeriodDay" +
                                                       "    JOIN Property ON Property.ID = " + propertyID +
                                                       "    JOIN RevenueCenterPeriodStandardSet ON RevenueCenterPeriodStandardSet.ID = RevenueCenterPeriodDay.RevenueCenterPeriodStandardSetID" +
                                                       "       AND RevenueCenterPeriodStandardSet.StandardSetID = " + standardSetId +
                                                       " WHERE RevenueCenterPeriodStandardSet.RevenueCenterPeriodID = " + periodID);
      try {
         while (periodRS.next()) {
            daysOpen.put(periodRS.getInt("DayNo"), periodRS.getBoolean("IsOpen"));
         }
      }
      finally {
         periodRS.close();
      }
   }

   public static KBI createKBI(TRecordset kbiRS, KBIReaderWriter kbiReaderWriter) throws DataAccessException {
      KBIType kbiType;
      if (kbiReaderWriter.getKBIMode() == KBIMode.BUDGET) {
         kbiType = KBIType.getKBIType(kbiRS.getString("BudgetKBITypeCode"));
      }
      else {
         kbiType = KBIType.getKBIType(kbiRS.getString("LaborKBITypeCode"));
      }

      KBI kbi;
      switch (kbiType) {
         case INPUT:
            kbi = new InputKBI();
            break;
         case CALCULATED:
            kbi = new CalculatedKBI();
            break;
         case STATISTICAL:
            kbi = new StatisticalKBI();
            break;
         case PERCENT_OF_BASE:
         default:
            kbi = new PercentOfBaseKBI();
            break;
      }

      kbi.setKBIReaderWriter(kbiReaderWriter);
      kbi.load(kbiRS);
      return kbi;
   }
}
