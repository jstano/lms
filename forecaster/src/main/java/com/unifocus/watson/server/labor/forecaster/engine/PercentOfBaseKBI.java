package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TCore;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;

import java.util.List;

public class PercentOfBaseKBI extends KBI {

   private int baseKBIID;
   private KBI baseKBI;
   private PercentOfBaseKBIAnalyzer percentOfBaseAnalyzer;

   public PercentOfBaseKBIAnalyzer getAnalyzer(int year) throws DataAccessException {
      //initially this was done with the load code, but the kbiReaderWriter is not set until after the kbi is created
      if (percentOfBaseAnalyzer == null) {
         if (baseKBI != null) {
            baseKBI.setKBIReaderWriter(kbiReaderWriter);
            baseKBI.setKBIList(kbiList);
         }

         //load the secondary percents
         List percents = kbiReaderWriter.loadKBIPercents(this);
         percentOfBaseAnalyzer = new PercentOfBaseKBIAnalyzer(kbiReaderWriter, this, percents, baseKBI);
      }

      return percentOfBaseAnalyzer;
   }

   /**
    * This implements the abstract function of the base KBI class. The formula(StringReader) is parsed
    * and the calculated KBIStat forecast value is computed. Returns this value.
    */
   public Double computeValue(TDate date, KBIStatType valueType) throws KBIComputeException, DataAccessException, InvalidDateException {
      return kbiReaderWriter.computePercentOfBaseKBI(this, date);
   }

   public int getBaseKBIID() {
      return baseKBIID;
   }

   public void setBaseKBI(KBI baseKBI) {
      this.baseKBI = baseKBI;
   }

   /**
    * Load the kbi data from the current row of the recordset.
    */
   protected void load(TRecordset kbiRS) throws DataAccessException {
      super.load(kbiRS);

      TRecordset relatedKBIRS = null;

      try {
         relatedKBIRS = new TRecordset(kbiRS.getConnection(), " SELECT baseKBIConfig.KBIID AS baseKBIID" +
                                                              " FROM KBIConfigPercent" +
                                                              "    JOIN KBIConfig baseKBIConfig ON KBIConfigPercent.BaseKBIConfigID = baseKBIConfig.ID" +
                                                              " WHERE KBIConfigPercent.KBIConfigID = " + kbiConfigId +
                                                              "    AND KBIConfigPercent.Mode = " + TCore.quoteSQLString(kbiReaderWriter.getKBIMode().getCode()));

         if (relatedKBIRS.next()) {
            baseKBIID = relatedKBIRS.getInt("baseKBIID");
         }
      }
      finally {
         if (relatedKBIRS != null) {
            relatedKBIRS.close();
         }
      }
   }
}
