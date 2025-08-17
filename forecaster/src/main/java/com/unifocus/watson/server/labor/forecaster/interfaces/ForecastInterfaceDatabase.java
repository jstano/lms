package com.unifocus.watson.server.labor.forecaster.interfaces;

import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.db.TDatabase;
import com.unifocus.uniportal.server.dao.WatsonDatabaseDAO;
import com.unifocus.uniportal.server.hibernate.entity.WatsonDatabase;
import com.unifocus.watson.common.enums.GlobalDataKey;
import com.unifocus.watson.server.dao.GlobalDataDAO;
import com.unifocus.watson.shared.WatsonDataSql;
import com.unifocus.watson.shared.WatsonServerSession;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Scope("prototype")
public class ForecastInterfaceDatabase {

   public boolean connect(WatsonServerSession watsonSession, Connection connection) {

      this.watsonSession = watsonSession;
      this.connection = connection;
      return initializeDatabase();
   }

   private boolean initializeDatabase() {

      String forecastInterfaceDBName = getDatabaseName();

      if (forecastInterfaceDBName != null) {
         forecastInterfaceDB = watsonDatabaseDAO.findByName(forecastInterfaceDBName);
      }

      if (forecastInterfaceDB == null) {
         errorCode = INVALID_DATABASE;
         return false;
      }

      watsonData = new WatsonDataSql(watsonSession, connection);

      return true;
   }

   private String getDatabaseName() {

      String tag = GlobalDataKey.forecastInterfaceDBName.getTag();
      String defaultValue = (String)GlobalDataKey.forecastInterfaceDBName.getDefaultValue();

      return globalDataDAO.getValueAsString(tag, defaultValue);
   }

   public WatsonDataSql getWatsonData() {

      return watsonData;
   }

   public String getErrorCode() {

      return errorCode;
   }

   public void setErrorCode(String errorCode) {

      this.errorCode = errorCode;
   }

   public TDatabase getDatabase() {

      if (forecastInterfaceDB == null) {
         throw new RuntimeException(INVALID_DATABASE);
      }
      return forecastInterfaceDB.getDatabase();
   }

   private WatsonDataSql watsonData;
   private String errorCode;
   private WatsonDatabase forecastInterfaceDB;
   private WatsonServerSession watsonSession;
   private Connection connection;

   @Resource
   private GlobalDataDAO globalDataDAO;

   @Resource
   private WatsonDatabaseDAO watsonDatabaseDAO;

   private static final String INVALID_DATABASE = "INVALID_FORECAST_INTERFACE_DATABASE";
}
