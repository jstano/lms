package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;

import java.util.ArrayList;

/**
 * This is the base class for all market segment total classes.
 * The syntax for these functions is:
 *
 * @ FUNCTION_NAME(segment_type,day_offset)
 * segment_types: ALL,TRANSIENT,GROUP,CONTRACT,CASINO
 */
public abstract class MarketSegmentTotalFunction extends KBIListFunction {

   protected MarketSegmentTotalFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException {

      super(formula);

      parseMarketType(formulaReader);

      if (!marketType.equalsIgnoreCase("ALL") && !marketType.equalsIgnoreCase("TRANSIENT") && !marketType.equalsIgnoreCase("GROUP") && !marketType.equalsIgnoreCase("CONTRACT") && !marketType
                                                                                                                                                                                       .equalsIgnoreCase("CASINO")) {
         throw new KBIComputeException(formula.kbi.getCode(),
                                       "The segment type parameter is not correct. It must be one of ALL,TRANSIENT,GROUP,CONTRACT, or CASINO.");
      }

      parseDayOffset(formulaReader);
   }

   private void parseMarketType(FormulaReader formulaReader) throws KBIComputeException {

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

      marketType = temp.toString();
   }

   private void parseDayOffset(FormulaReader formulaReader) throws KBIComputeException {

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
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the closing parenthesis for the function parameters.");
      }

      try {
         dayOffset = Integer.parseInt(temp.toString());
      }
      catch (NumberFormatException x) {
         throw new KBIComputeException(formula.kbi.getCode(), "The day offset parameter must be numeric.");
      }
   }

   protected Double getMarketSegmentTotal(String kbiType, TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      if (kbiIDs == null) {
         kbiIDs = new ArrayList();

         // build the sql statement to loop thru the market segments
         StringBuffer marketSQL = new StringBuffer();

         marketSQL.append("select * from MarketGroup mg,MarketSegment ms where mg.ID = ms.MarketGroupID and mg.PropertyID = ");
         marketSQL.append(getProperty().getId());

         if (marketType.equalsIgnoreCase("ALL")) {
            marketSQL.append(" and MSTypeCode <> 'CS' order by lower(mg.Name)");
         }
         else if (marketType.equalsIgnoreCase("TRANSIENT")) {
            marketSQL.append(" and MSTypeCode = 'TR'");
         }
         else if (marketType.equalsIgnoreCase("GROUP")) {
            marketSQL.append(" and MSTypeCode = 'GR'");
         }
         else if (marketType.equalsIgnoreCase("CONTRACT")) {
            marketSQL.append(" and MSTypeCode = 'CN'");
         }
         else if (marketType.equalsIgnoreCase("CASINO")) {
            marketSQL.append(" and MSTypeCode = 'CS'");
         }

         // loop thru the market segments and build the list of kbi ids
         TRecordset marketRS = null;

         try {
            marketRS = new TRecordset(getConnection(), marketSQL.toString());

            while (marketRS.next()) {
               int kbiID = 0;

               if (kbiType.equals("A")) {
                  kbiID = marketRS.getInt("ArrivalsKBIID");
               }
               else if (kbiType.equals("D")) {
                  kbiID = marketRS.getInt("DeparturesKBIID");
               }
               else if (kbiType.equals("G")) {
                  kbiID = marketRS.getInt("GuestsKBIID");
               }
               else if (kbiType.equals("R")) {
                  kbiID = marketRS.getInt("RoomsKBIID");
               }

               if (kbiID != 0) {
                  kbiIDs.add(new Integer(kbiID));
               }
            }
         }
         finally {
            if (marketRS != null) {
               marketRS.close();
            }
         }
      }

      return getKBITotal(date, dayOffset, valueType);
   }

   private String marketType;
   private int dayOffset;
}
