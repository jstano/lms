package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

import java.util.Iterator;

/**
 * This class implements the Sum function.
 * The syntax for this function is:
 *
 * @SUM(expr1,expr2,...)
 * @SUM(#kbi_code[day_offset],#kbi_code[day_offset],...)
 */
public class SumFunction extends ExpressionListFunction {

   public SumFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      super(formula, formulaReader);
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      double total = 0.0;

      Iterator expressionIterator = expressions.iterator();

      while (expressionIterator.hasNext()) {
         String expression = (String)expressionIterator.next();

         Double value = calculateExpression(expression, date, valueType);

         total += value.doubleValue();
      }

      return new Double(total);
   }
}
