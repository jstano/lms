package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;

import java.util.ArrayList;
import java.util.List;

/**
 * This class implements is the base for all function that take a list of kbis.
 * The syntax for these functions are:
 *
 * @FUNCTION_NAME(#kbi_code[day_offset],#kbi_code[day_offset],...)
 */
public abstract class ExpressionListFunction extends Function {

   protected ExpressionListFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      super(formula);

      StringBuffer temp = new StringBuffer();

      boolean parsedOK = false;

      int numberParens = 1;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == '(') {
            numberParens++;
         }
         else if (ch == ')') {
            numberParens--;

            if (numberParens == 0) {
               expressions.add(temp.toString());

               parsedOK = true;
               break;
            }
         }
         else if (ch == ',' && numberParens == 1) {
            expressions.add(temp.toString());

            ch = '\0';

            temp.setLength(0);
         }

         if (ch != '\0') {
            temp.append(ch);
         }
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "The function has an incorrect number of parameters.");
      }
   }

   protected List expressions = new ArrayList();
}
