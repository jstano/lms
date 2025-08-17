package com.unifocus.watson.server.labor.forecaster.interfaces;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.LegacyDatePeriod;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.progress.NullProgress;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.db.ConnectionPool;
import com.unifocus.tbx.db.TQuery;
import com.unifocus.tbx.db.TRecordset;
import com.unifocus.tbx.hibernate.HibernateConnection;
import com.unifocus.uniportal.server.dao.WatsonDatabaseDAO;
import com.unifocus.uniportal.server.hibernate.entity.WatsonDatabase;
import com.unifocus.watson.common.enums.WatsonTaskKey;
import com.unifocus.watson.server.command.WatsonTaskDataAccessCommand;
import com.unifocus.watson.server.dao.ForecastKBIMappingDAO;
import com.unifocus.watson.server.dao.KBIStatDAO;
import com.unifocus.watson.server.hibernate.entity.ForecastKBIMapping;
import com.unifocus.watson.server.hibernate.entity.KBI;
import com.unifocus.watson.server.hibernate.entity.KBIStat;
import com.unifocus.watson.server.hibernate.entity.Property;
import com.unifocus.watson.server.labor.engine.EngineMain;
import com.unifocus.watson.server.labor.forecaster.engine.ForecastMode;
import com.unifocus.watson.server.spring.WatsonServerContext;
import com.unifocus.watson.shared.WatsonServerSession;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Scope("prototype")
public class ForecastInterfaceDataImportWatsonCommand extends WatsonTaskDataAccessCommand<String> {

   public ForecastInterfaceDataImportWatsonCommand(LocalDate startDate, LocalDate endDate) {

      this.startDate = startDate;
      this.endDate = endDate;
   }

   @Override
   public String execute() {

      Connection connection = new HibernateConnection(getSession());

      try {
         if (!initializeData(connection)) {
            resultCode = forecastInterfaceDatabase.getErrorCode();
            return forecastInterfaceDatabase.getErrorCode();
         }

         if (!kbiMappingList.isEmpty()) {
            saveForecastInterfaceData();
            recalculateKBIs(connection);

            resultCode = SUCCESS;
            return SUCCESS;
         }

         resultCode = NO_DATA;
         return NO_DATA;
      }
      finally {
         connection.close();
      }
   }

   private boolean initializeData(Connection connection) {

      if (initializeProperty() && initializeDatabase(connection)) {
         loadKBIMappingList();

         if (kbiMappingList != null && kbiMappingList.size() > 0) {
            loadForecastInterfaceData();
            return true;
         }
         else {
            forecastInterfaceDatabase.setErrorCode(NO_KBI_MAPPING);
         }
      }

      return false;
   }

   private boolean initializeDatabase(Connection connection) {

      forecastInterfaceDatabase = WatsonServerContext.getBean(ForecastInterfaceDatabase.class);

      return forecastInterfaceDatabase.connect(watsonSession, connection);
   }

   private boolean initializeProperty() {

      property = currentProperty.getProperty();

      if (property == null) {
         forecastInterfaceDatabase.setErrorCode(INVALID_PROPERTY);
      }

      return property != null;
   }

   private void loadKBIMappingList() {

      kbiMappingList = forecastKBIMappingDAO.findAllForProperty(property);
   }

   @Override
   public WatsonTaskKey getWatsonTaskKey() {

      return WatsonTaskKey.FORECAST_INTERFACE_IMPORT;
   }

   @Override
   public String getWatsonTaskNotes() {

      return (resultCode == null ? "" : resultCode + " - ") + "Forecast Interface Data imported for " + startDate.toString("yyyy-MM-dd") + " to " + endDate
                                                                                                                                                       .toString("yyyy-MM-dd");
   }

   private void recalculateKBIs(Connection connection) {

      EngineMain.getInstance(forecastInterfaceDatabase.getWatsonData(), new NullProgress())
                .updateCalculatedKBIs(connection, ForecastMode.UPDATE_FST, new TDate(startDate), new TDate(endDate));
   }

   private void saveForecastInterfaceData() {

      try {
         loadKBIStats();
         clearKBIStatForecastValues();

         for (ForecastKBIInterfaceData interfaceData : forecastInterfaceData) {
            addToKBIStats(interfaceData);
         }
         getSession().flush();
      }
      catch (Throwable x) {
         if (x instanceof DataAccessException) {
            throw (DataAccessException)x;
         }

         throw new DataAccessException(x);
      }
   }

   private void loadKBIStats() {

      kbiStatList = kbiStatDAO.getKBIStats(getKBIIDList(), new LegacyDatePeriod(startDate, endDate));
   }

   private List<Integer> getKBIIDList() {

      List<Integer> kbiIDList = new ArrayList<Integer>();

      for (ForecastKBIMapping kbiMap : kbiMappingList) {
         if (!kbiIDList.contains(kbiMap.getKBI().getID())) {
            kbiIDList.add(kbiMap.getKBI().getID());
         }
      }

      return kbiIDList;
   }

   private void clearKBIStatForecastValues() {

      for (KBIStat kbiStat : kbiStatList) {
         kbiStat.setAdjValue(0);
         kbiStat.setEstValue(0);
         kbiStat.setFstValue(0);
      }
   }

   private void addToKBIStats(ForecastKBIInterfaceData interfaceData) {

      KBI kbi = getKBIForCode(interfaceData.getExternalRefCode());
      LocalDate statDate = interfaceData.getStatDate().toLocalDate();
      int value = interfaceData.getValue();

      if (kbi != null) {
         KBIStat kbiStat = getKBIStatForKBIAndDate(kbi, statDate);

         if (kbiStat == null) {
            kbiStat = createNewKBIStatForKBIAndDate(kbi, statDate);
         }

         kbiStat.setAdjValue(kbiStat.getAdjValue() + value);
         kbiStat.setFstValue(kbiStat.getFstValue() + value);
         kbiStat.setEstValue(kbiStat.getEstValue() + value);

         getSession().saveOrUpdate(kbiStat);
      }
   }

   private KBI getKBIForCode(String mapCode) {

      for (ForecastKBIMapping kbiMap : kbiMappingList) {
         if (kbiMap.getMappingCode().equalsIgnoreCase(mapCode)) {
            return kbiMap.getKBI();
         }
      }

      return null;
   }

   private KBIStat getKBIStatForKBIAndDate(KBI kbi, LocalDate statDate) {

      for (KBIStat kbiStat : kbiStatList) {
         if (kbiStat.getKBI().getID() == kbi.getID() && kbiStat.getDate().isEqual(statDate)) {
            return kbiStat;
         }
      }

      return null;
   }

   private KBIStat createNewKBIStatForKBIAndDate(KBI kbi, LocalDate statDate) {

      KBIStat kbiStat = new KBIStat();

      kbiStat.setKBI(kbi);
      kbiStat.setDate(statDate);
      kbiStat.setAdjValue(0);
      kbiStat.setFstValue(0);
      kbiStat.setEstValue(0);

      kbiStatList.add(kbiStat);

      return kbiStat;
   }

   private void loadForecastInterfaceData() {

      forecastInterfaceData = new ArrayList<ForecastKBIInterfaceData>();

      Connection revIFConnection = ConnectionPool.getConnection(forecastInterfaceDatabase.getDatabase());

      try {
         WatsonDatabase watsonDatabase = watsonDatabaseDAO.findByName(watsonSession.getDatabase().getName());
         String sql = "select * from ForecastKBIInterfaceData where DatabaseID = ? and PropertyID = ? and StatDate >= ? and StatDate <= ? order by StatDate";

         TQuery query = new TQuery(revIFConnection, sql);

         query.clearParameters();
         query.setInt(1, watsonDatabase.getID());
         query.setInt(2, forecastInterfaceDatabase.getWatsonData().getProperty().getId());
         query.setDate(3, startDate);
         query.setDate(4, endDate);

         TRecordset revInterfaceRS = query.executeQuery();

         while (revInterfaceRS.next()) {
            ForecastKBIInterfaceData ifData = new ForecastKBIInterfaceData();

            ifData.setStatDate(revInterfaceRS.getDate("StatDate"));
            ifData.setExternalRefCode(revInterfaceRS.getString("externalRefCode"));
            ifData.setValue(revInterfaceRS.getInt("ForecastValue"));

            forecastInterfaceData.add(ifData);
         }
      }
      finally {
         revIFConnection.close();
      }
   }

   private LocalDate startDate;
   private LocalDate endDate;
   private List<ForecastKBIMapping> kbiMappingList;
   private List<ForecastKBIInterfaceData> forecastInterfaceData;
   private List<KBIStat> kbiStatList;
   private Property property;
   private ForecastInterfaceDatabase forecastInterfaceDatabase;
   private String resultCode;

   @Autowired
   private ForecastKBIMappingDAO forecastKBIMappingDAO;

   @Autowired
   private KBIStatDAO kbiStatDAO;

   @Autowired
   private WatsonServerSession watsonSession;

   @Autowired
   private WatsonDatabaseDAO watsonDatabaseDAO;

   private static final String SUCCESS = "SUCCESS";
   private static final String NO_DATA = "NO_DATA";
   private static final String NO_KBI_MAPPING = "NO_KBI_MAPPING";
   private static final String INVALID_PROPERTY = "INVALID_PROPERTY_CODE";
}
