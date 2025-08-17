package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.db.TRecordset;

import java.util.ArrayList;
import java.util.List;

public class StatisticalKBI extends KBI {

   protected List statDays = new ArrayList();
   protected StatisticalKBIAnalyzer analyzer;

   /**
    * Return the analyzer object used to calculate statictical KBIs.
    *
    * @return
    */
   public StatisticalKBIAnalyzer getAnalyzer() {
      if (analyzer == null) {
         analyzer = new StatisticalKBIAnalyzer(kbiReaderWriter, kbiList, this, statDays);
      }
      return analyzer;
   }

   /**
    * Perform the statistical calculations for the specified date.
    */
   public Double computeValue(TDate date, KBIStatType statType) throws KBIComputeException, DataAccessException, InvalidDateException {
      return kbiReaderWriter.computeStatisticalKBI(this, date);
   }

   public boolean isTAESKBI(TDate date) {
      return ((StatKBI)statDays.get(date.dayOfWeek()-1)).getType() == StatKBIType.TAES;
   }

   /**
    * Load the kbi data from the current row of the recordset.
    */
   protected void load(TRecordset kbiRS) throws DataAccessException {
      super.load(kbiRS);

      statDays.clear();
      statDays.add(null);
      statDays.add(null);
      statDays.add(null);
      statDays.add(null);
      statDays.add(null);
      statDays.add(null);
      statDays.add(null);

      TRecordset statisticalRS = null;

      try {
         Connection connection = kbiRS.getConnection();

         String modeCode = kbiReaderWriter.getKBIMode().getCode();
         String sql = " SELECT KBIConfigStatistical.TypeCode, KBIConfigStatistical.DayNo," +
                      "        TAESRelatedKBIConfig.KBIID AS TAESRelatedKBIID," +
                      "        regressionRelatedKBIConfig.KBIID AS regressionRelatedKBIID, KBIConfigRegression.OperationTypeCode " +
                      " FROM KBIConfig" +
                      "    JOIN KBIConfigStatistical ON KBIConfig.ID = KBIConfigStatistical.KBIConfigID" +
                      "    LEFT JOIN KBIConfigTAES on KBIConfigStatistical.KBIConfigID = KBIConfigTAES.KBIConfigID" +
                      "       AND KBIConfigTAES.Mode = '" + modeCode + "'" +
                      "       AND KBIConfigStatistical.DayNo = KBIConfigTAES.DayNo" +
                      "    LEFT JOIN KBIConfig TAESRelatedKBIConfig ON KBIConfigTAES.RelatedKBIConfigID = TAESRelatedKBIConfig.ID" +
                      "    LEFT JOIN KBIConfigRegression on KBIConfigStatistical.KBIConfigID = KBIConfigRegression.KBIConfigID" +
                      "       AND KBIConfigRegression.Mode = '" + modeCode + "'" +
                      "       AND KBIConfigStatistical.DayNo = KBIConfigRegression.DayNo" +
                      "    LEFT JOIN KBIConfig regressionRelatedKBIConfig ON KBIConfigRegression.RelatedKBIConfigID = regressionRelatedKBIConfig.ID" +
                      " WHERE KBIConfig.ID = " + kbiConfigId;

         statisticalRS = new TRecordset(connection, sql);

         while (statisticalRS.next()) {

            int dayNo = statisticalRS.getInt("DayNo");
            String typeCode = statisticalRS.getString("TypeCode");

            if (typeCode.equals("T")) {
               int relatedKBIID = statisticalRS.getInt("TAESRelatedKBIID");
               if (relatedKBIID > 0) {
                  statDays.set(dayNo - 1, new StatKBI(relatedKBIID));
               }
            }
            else {
               if (typeCode.equals("R")) {
                  int relatedKBIID = statisticalRS.getInt("regressionRelatedKBIID");
                  if (relatedKBIID > 0) {
                     String relatedKBIOpType = statisticalRS.getString("OperationTypeCode");
                     StatKBI statKBI = (StatKBI)statDays.get(dayNo - 1);
                     if (statKBI == null) {
                        statKBI = new StatKBI(StatKBIType.REGRESSION);
                     }
                     statKBI.addRelatedKBI(new StatRelatedKBI(relatedKBIID, StatOpType.getStatOpType(relatedKBIOpType)));
                     statDays.set(dayNo - 1, statKBI);
                  }
               }
            }
         }

         // make sure that all 7 days contain a valid object
         for (int i = 0; i < 7; i++) {
            if (statDays.get(i) == null) {
               statDays.set(i, new StatKBI(StatKBIType.REGRESSION));
            }
         }
      }
      finally {
         if (statisticalRS != null) {
            statisticalRS.close();
         }
      }
   }
}
