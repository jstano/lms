package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;
import com.unifocus.watson.budget.engines.forecast.BudgetKBIReaderWriter;

/**
 * This class implements the PastAverage function.
 * The syntax for this function is:
 *
 * @READKBI(#kbi_code,dataSlot) Note: the dataSlot is optional and will default to UNITS if not specified.
 */
public class ReadBudgetKBIFunction extends Function {

   public ReadBudgetKBIFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      super(formula);

      parseKBICode(formulaReader);
      parseDataSlot(formulaReader);
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      KBIReaderWriter kbiReader = getKBIReaderWriter();
      KBI kbi = getKBIList().getKBI(kbiID);
      TDate statDate = date;

      return readKBIValue(kbi, statDate, kbiReader, valueType);
   }

   private Double readKBIValue(KBI kbi,
                               TDate statDate,
                               KBIReaderWriter kbiReader,
                               KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      Double value = null;

      // if we are being run from inside forecaster then cast the readerWriter
      // to a ForecastKBIReaderWriter object and use the appropriate methods
      // from there to read the data
      if (kbiReader instanceof BudgetKBIReaderWriter) {
         BudgetKBIReaderWriter budgetRW = (BudgetKBIReaderWriter)kbiReader;

         KBIStatData statData = budgetRW.readKBIStatData(kbi, statDate);

         if (dataSlot.equals("UNITS")) {
            value = statData.getFstValue();
         }
         else if (dataSlot.equals("DOLLARS")) {
            value = statData.getEstValue();
         }
         else if (dataSlot.equals("RATE")) {
            value = statData.getActValue();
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
         dataSlot = "UNITS";
      }

      kbiCode = temp.toString();
      kbiID = getKBIID(kbiCode);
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
   private String dataSlot;
}
