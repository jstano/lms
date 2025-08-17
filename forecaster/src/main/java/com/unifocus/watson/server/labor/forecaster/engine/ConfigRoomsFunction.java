package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

/**
 * This class implements the ConfigRooms function.
 * The syntax for this function is:
 *
 * @CFGROOMS()
 */
public class ConfigRoomsFunction extends Function {

   public ConfigRoomsFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException {

      super(formula);

      boolean parsedOK = false;

      // skip all characters in the parenthesis until a close ')' parenthesis is found
      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ')') {
            parsedOK = true;
            break;
         }
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the closing paranthesis for the function parameters.");
      }
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException {

      Double result = numberRooms;

      if (result == null) {
         result = new Double(getProperty().getNumberRooms());
      }

      return result;
   }

   private Double numberRooms;
}
