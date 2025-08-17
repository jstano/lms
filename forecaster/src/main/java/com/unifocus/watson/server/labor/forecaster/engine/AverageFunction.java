package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

import java.util.Iterator;

/**
 * This class implements the Average function.
 * The syntax for this function is:
 *
 * @AVG(expr1,expr2,...)
 * @AVG(#kbi_code[day_offset],#kbi_code[day_offset],...)
 */
public class AverageFunction extends ExpressionListFunction {

   public AverageFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      super(formula, formulaReader);
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      double total = 0.0;
      int count = 0;

      Iterator expressionIterator = expressions.iterator();

      while (expressionIterator.hasNext()) {
         String expression = (String)expressionIterator.next();

         Double value = calculateExpression(expression, date, valueType);

         if (value.doubleValue() != 0.0) {
            total += value.doubleValue();
            count++;
         }
      }

      if (count > 0) {
         return new Double(total / (double)count);
      }
      else {
         return new Double(0.0);
      }
   }
}
