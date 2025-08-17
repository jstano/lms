package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TCore;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;
import com.unifocus.watson.labor.data.FNYPeriod;

/**
 * This class manages the retrieval of KBI values.
 * The syntax used to specify KBIs is:
 * #kbi_code[day_offset]
 */
public class KBICode {

   public KBICode(FormulaReader formulaReader, KBIFormula formula) throws KBIComputeException, DataAccessException {

      this.formula = formula;

      kbiCode = getKBICode(formulaReader);
      kbiID = getKBIID(formula.getProperty().getId(), kbiCode);
      dayOffset = getDayOffset(formulaReader);
   }

   public Double calculate(TDate date, KBIReaderWriter kbiReaderWriter, KBIStatType valueType) throws KBIComputeException, DataAccessException, InvalidDateException {

      KBI kbi = formula.getKBIList().getKBI(kbiID);

      Double result;

      if (kbi != null) {
         TDate dateToRead = new TDate(date, dayOffset);

         kbiReaderWriter.checkPeriodForDate(dateToRead, kbi);

         result = kbiReaderWriter.readKBIOverrideValue(kbi, dateToRead);

         if (result == null) {
            result = kbiReaderWriter.readKBIValue(kbi, dateToRead, valueType);
         }

         if (result == null) {
            result = new Double(0.0);
         }
      }
      else {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the KBI " + kbiCode + " in the database.");
      }

      return result;
   }

   private String getKBICode(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      boolean foundBracket = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == '[') {
            foundBracket = true;
            break;
         }

         temp.append(ch);
      }

      if (!foundBracket) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to locate the day offset bracket.");
      }

      return temp.toString();
   }

   private int getDayOffset(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      boolean foundBracket = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ']') {
            foundBracket = true;
            break;
         }

         temp.append(ch);
      }

      if (!foundBracket) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the closing bracket for the day offset.");
      }

      return Integer.parseInt(temp.toString());
   }

   private int getKBIID(int propertyID, String kbiCode) throws DataAccessException {

      int kbiID = 0;

      TRecordset kbiRS = null;

      KBI kbi = formula.getKBIList().getKBI(kbiCode);

      if (kbi == null) {
         // This should theoretically never get executed
         try {
            kbiRS = new TRecordset(formula.getConnection(),
                                   "select ID from KBI where PropertyID = " + propertyID + " and Code = " + TCore.quoteSQLString(kbiCode));

            if (kbiRS.next()) {
               kbiID = kbiRS.getInt("ID");
            }
         }
         finally {
            if (kbiRS != null) {
               kbiRS.close();
            }
         }
      }
      else {
         kbiID = kbi.getId();
      }

      return kbiID;
   }

   private String kbiCode;
   private int kbiID;
   private int dayOffset;

   private KBIFormula formula;
}
