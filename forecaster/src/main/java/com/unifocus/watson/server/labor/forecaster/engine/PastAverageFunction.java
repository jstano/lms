package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;

/**
 * This class implements the PastAverage function.
 * The syntax for this function is:
 *
 * @PAVG(number_data_points,#kbi_code[day_offset]) Note: the day_offset is not used.
 */
public class PastAverageFunction extends Function {

   public PastAverageFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      super(formula);

      parseNumberDataPoints(formulaReader);
      parseKBICode(formulaReader);

      analyzer = new PastAverageAnalyzer(kbiID, numberDataPoints, getKBIReaderWriter(), getKBIList());
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      return analyzer.calculate(date);
   }

   private void parseNumberDataPoints(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      boolean parsedOK = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ',') {
            parsedOK = true;
            break;
         }

         temp.append(ch);
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "The function has an incorrect number of parameters.");
      }

      try {
         numberDataPoints = Integer.parseInt(temp.toString());
      }
      catch (NumberFormatException x) {
         throw new KBIComputeException(formula.kbi.getCode(), "The number of data points parameter must be numeric.");
      }
   }

   private void parseKBICode(FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      StringBuffer temp = new StringBuffer();

      // skip the leading # symbol
      if (formulaReader.hasNext()) {
         formulaReader.next();
      }

      boolean parsedOK = false;
      boolean foundBracket = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ')') {
            parsedOK = true;
            break;
         }
         else if (ch == '[') {
            foundBracket = true;
         }

         if (!foundBracket) {
            temp.append(ch);
         }
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the closing parenthesis for the function parameters.");
      }

      kbiCode = temp.toString();
      kbiID = getKBIID(kbiCode);
   }

   private int getKBIID(String code) throws DataAccessException {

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

   private int numberDataPoints;
   private String kbiCode;
   private int kbiID;

   private PastAverageAnalyzer analyzer;
}
