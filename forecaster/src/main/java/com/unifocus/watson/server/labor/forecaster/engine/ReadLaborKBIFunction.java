package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;

/**
 * This class implements the PastAverage function.
 * The syntax for this function is:
 *
 * @READKBI(#kbi_code,dayOffset,dataSlot) Note: the dataSlot is optional and will default to either ADJ or ACT depending on the forecast mode.
 */
public class ReadLaborKBIFunction extends Function {

   public ReadLaborKBIFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      super(formula);

      parseKBICode(formulaReader);
      parseDayOffset(formulaReader);
      parseDataSlot(formulaReader);
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBIReaderWriter kbiReader = getKBIReaderWriter();
      KBI kbi = getKBIList().getKBI(kbiID);
      TDate statDate = new TDate(date, -dayOffset);

      return readKBIValue(kbi, statDate, kbiReader, valueType);
   }

   private Double readKBIValue(KBI kbi,
                               TDate statDate,
                               KBIReaderWriter kbiReader,
                               KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      Double value;

      // if we are being run from inside forecaster then cast the readerWriter
      // to a ForecastKBIReaderWriter object and use the appropriate methods
      // from there to read the data
      if (kbiReader instanceof LaborKBIReaderWriter) {
         LaborKBIReaderWriter fstKBIReader = (LaborKBIReaderWriter)kbiReader;

         value = fstKBIReader.readKBIOverrideValue(kbi, statDate);

         if (value == null) {
            KBIStatData statData = fstKBIReader.readKBIStatData(kbi, statDate);

            if (dataSlot.equals("EST")) {
               value = statData.getEstValue();
            }
            else if (dataSlot.equals("FST")) {
               value = statData.getFstValue();
            }
            else if (dataSlot.equals("ADJ")) {
               value = statData.getAdjValue();
            }
            else if (dataSlot.equals("ACT")) {
               value = statData.getActValue();
            }
         }
      }
      else {
         value = kbiReader.readKBIValue(kbi, statDate, valueType);
      }

      if (value == null) {
         value = new Double(0.0);
      }

      return value;
   }

   private void parseKBICode(FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      StringBuffer temp = new StringBuffer();

      // skip the leading # symbol
      if (formulaReader.hasNext()) {
         formulaReader.next();
      }

      boolean parsedOK = false;
      boolean foundParen = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ',' || ch == ')') {
            parsedOK = true;

            if (ch == ')') {
               foundParen = true;
            }

            break;
         }

         temp.append(ch);
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "The function has an incorrect number of parameters.");
      }

      if (foundParen) {
         dayOffset = 0;
         dataSlot = "ADJ";
      }

      kbiCode = temp.toString();
      kbiID = getKBIID(kbiCode);
   }

   private void parseDayOffset(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      boolean parsedOK = false;
      boolean foundParen = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ',' || ch == ')') {
            parsedOK = true;

            if (ch == ')') {
               foundParen = true;
            }

            break;
         }

         temp.append(ch);
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "The function has an incorrect number of parameters.");
      }

      if (foundParen) {
         dataSlot = "ADJ";
      }

      try {
         dayOffset = Integer.parseInt(temp.toString());
      }
      catch (NumberFormatException x) {
         throw new KBIComputeException(formula.kbi.getCode(), "The day offset parameter must be numeric.");
      }
   }

   private void parseDataSlot(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      boolean parsedOK = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ')') {
            parsedOK = true;
            break;
         }

         temp.append(ch);
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "The function has an incorrect number of parameters.");
      }

      dataSlot = temp.toString();
   }

   public int getKBIID(String code) throws DataAccessException {

      int result = 0;

      TRecordset kbiRS = null;

      try {
         kbiRS = new TRecordset(getConnection(), "select ID from KBI where PropertyID = " + getProperty().getId() + " and Code = '" + code + "'");

         if (kbiRS.next()) {
            result = kbiRS.getInt("ID");
         }
      }
      finally {
         if (kbiRS != null) {
            kbiRS.close();
         }
      }

      return result;
   }

   private String kbiCode;
   private int kbiID;
   private int dayOffset;
   private String dataSlot;
}
