package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TCore;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.db.TRecordset;

import java.util.ArrayList;

/**
 * This class implements the RevenueTotal function.
 * The syntax fvor this function is:
 *
 * @REVTTL(revenue_center_name,units,day_offset)
 */
public class RevenueTotalFunction extends KBIListFunction {

   public RevenueTotalFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException {

      super(formula);

      parseRevenueCenterName(formulaReader);
      parseUnits(formulaReader);
      parseDayOffset(formulaReader);
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      if (kbiIDs == null) {
         kbiIDs = new ArrayList();

         // find the revenue center id
         TRecordset revCenterRS = null;
         TRecordset revPeriodRS = null;
         TRecordset unitRS = null;

         try {
            if (revenueCenterName.equalsIgnoreCase("<ALL>")) {
               revCenterRS = new TRecordset(getConnection(), "select * from RevenueCenter where PropertyID = " + getProperty().getId());
            }
            else {
               revCenterRS = new TRecordset(getConnection(),
                                            "select * from RevenueCenter where Name = " + TCore.quoteSQLString(revenueCenterName) + " and PropertyID = " + getProperty()
                                                                                                                                                              .getId());
            }

            while (revCenterRS.next()) {
               int revenueCenterID = revCenterRS.getInt("ID");

               // find the unit id
               int unitID = 0;

               unitRS = new TRecordset(getConnection(), "select * from Unit where Name = " + TCore.quoteSQLString(units));

               if (unitRS.next()) {
                  unitID = unitRS.getInt("ID");
               }

               // find all revenue center periods that match the revenue center id and unit id
               revPeriodRS = new TRecordset(getConnection(),
                                            "select * from RevenueCenterPeriod where RevenueCenterID = " + revenueCenterID + " and UnitID = " + unitID);

               while (revPeriodRS.next()) {
                  int kbiID = revPeriodRS.getInt("KBIID");

                  if (kbiID != 0) {
                     kbiIDs.add(new Integer(kbiID));
                  }
               }

               revPeriodRS.close();
               revPeriodRS = null;
            }
         }
         finally {
            if (revCenterRS != null) {
               revCenterRS.close();
            }

            if (revPeriodRS != null) {
               revPeriodRS.close();
            }

            if (unitRS != null) {
               unitRS.close();
            }
         }
      }

      return getKBITotal(date, dayOffset, valueType);
   }

   private void parseRevenueCenterName(FormulaReader formulaReader) throws KBIComputeException {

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

      revenueCenterName = temp.toString();
   }

   private void parseUnits(FormulaReader formulaReader) throws KBIComputeException {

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

      units = temp.toString();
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
         dayOffset = Integer.parseInt(temp.toString().trim());
      }
      catch (NumberFormatException x) {
         throw new KBIComputeException(formula.kbi.getCode(), "The day offset parameter must be numeric.");
      }
   }

   private String revenueCenterName;
   private String units;
   private int dayOffset;
}
