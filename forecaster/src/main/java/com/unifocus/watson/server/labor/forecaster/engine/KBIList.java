package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.db.TRecordset;
import com.unifocus.watson.shared.IWatsonData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class KBIList {

   protected List<KBI> kbiList = new ArrayList<KBI>();
   protected Map<Integer, KBI> kbiIDMap = new HashMap<Integer, KBI>();
   protected Map<String, KBI> kbiCodeMap = new HashMap<String, KBI>();

   protected KBIReaderWriter kbiReaderWriter;
   protected int kbiSetId;

   /**
    * Create an empty kbi list object.
    */
   public KBIList(KBIReaderWriter kbiReaderWriter, int kbiSetId) {
      this.kbiReaderWriter = kbiReaderWriter;
      this.kbiSetId = kbiSetId;
   }

   public void loadKBIs(IWatsonData watsonData, Connection connection) throws DataAccessException {
      TRecordset kbiRS = null;
      try {
         kbiRS = new TRecordset(connection, " SELECT KBI.ID AS kbiID, KBI.PropertyID, KBI.Name, KBI.Code, KBI.UnitID," +
                                            "        KBIConfig.ID AS kbiConfigID, KBIConfig.IsPrimary," +
                                            "        KBIBudgetConfig.BudgetKBITypeCode, KBILaborConfig.LaborKBITypeCode" +
                                            " FROM KBI" +
                                            "    JOIN KBIConfig ON KBIConfig.KBIID = KBI.ID" +
                                            "       AND KBIConfig.KBISetID = " + kbiSetId +
                                            "    JOIN KBIBudgetConfig ON KBIBudgetConfig.KBIID = KBI.ID" +
                                            "       AND KBIBudgetConfig.KBISetID = " + kbiSetId +
                                            "    JOIN KBILaborConfig ON KBILaborConfig.KBIID = KBI.ID" +
                                            "       AND KBILaborConfig.KBISetID = " + kbiSetId +
                                            " WHERE KBI.PropertyID = " + watsonData.getProperty().getId() +
                                            " ORDER BY KBI.Name");
         while (kbiRS.next()) {
            addKBI(KBI.createKBI(kbiRS, kbiReaderWriter));
         }

         loadBasisForPercentOfBaseKBIs();
      }
      finally {
         if (kbiRS != null) {
            kbiRS.close();
         }
      }
   }

   public void addKBI(KBI kbi) {
      kbiList.add(kbi);
      kbiIDMap.put(kbi.getId(), kbi);
      kbiCodeMap.put(kbi.getCode(), kbi);
      kbi.setKBIList(this);
   }

   /**
    * Return an iterator to the kbis in the map.
    */
   public Iterator<KBI> getKBIIterator() {
      return kbiList.iterator();
   }

   public KBI getKBI(int kbiID) {
      return kbiIDMap.get(kbiID);
   }

   /**
    * Return a kbi for the specified kbi id. If the kbi
    * is in the local cache then return that object.
    */
   public KBI getKBI(String code) {
      return kbiCodeMap.get(code);
   }

   private void loadBasisForPercentOfBaseKBIs() {
      for (KBI kbi : kbiList) {
         if (kbi instanceof PercentOfBaseKBI) {
            PercentOfBaseKBI percentOfBaseKBI = (PercentOfBaseKBI)kbi;
            KBI baseKBI = kbiIDMap.get(percentOfBaseKBI.getBaseKBIID());
            percentOfBaseKBI.setBaseKBI(baseKBI);
         }
      }
   }
}
