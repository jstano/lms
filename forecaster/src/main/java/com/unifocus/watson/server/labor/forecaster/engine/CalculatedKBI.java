package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TCore;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;

public class CalculatedKBI extends KBI {

   protected String formulaText;
   protected KBIFormula formula;

   public String getFormulaText() {
      return formulaText;
   }

   public KBIFormula getFormula() {
      if (formula == null) {
         formula = new KBIFormula(this, kbiReaderWriter, kbiList, formulaText);
      }
      return formula;
   }

   /**
    * This implements the abstract function of the base KBI class. The formula(StringReader) is parsed
    * and the calculated KBIStat forecast value is computed. Returns this value.
    */
   @Override
   public Double computeValue(TDate date, KBIStatType statType) throws KBIComputeException, DataAccessException, InvalidDateException {

      return kbiReaderWriter.computeCalculatedKBI(this, date, statType);
   }

   protected void load(TRecordset kbiRS) throws DataAccessException {
      super.load(kbiRS);

      TRecordset recordset = new TRecordset(kbiRS.getConnection(), " SELECT KBIConfigFormula.FormulaText" +
                                                                   " FROM KBIConfig" +
                                                                   "    JOIN KBIConfigFormula ON KBIConfig.ID = KBIConfigFormula.KBIConfigID" +
                                                                   " WHERE KBIConfig.ID = " + kbiConfigId +
                                                                   "    AND KBIConfigFormula.Mode = " + TCore.quoteSQLString(kbiReaderWriter.getKBIMode().getCode()));

      formulaText = null;
      try {
         if (recordset.next()) {
            formulaText = recordset.getString("FormulaText");
         }
      }
      finally {
         recordset.close();
      }
   }
}
