package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

/**
 * This class implements the Min function.
 * The syntax for this function is:
 *
 * @MIN(expr1,expr2)
 */
public class MinFunction extends Function {

   public MinFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException {

      super(formula);

      parseExpr1(formulaReader);
      parseExpr2(formulaReader);
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      Double expr1Value = calculateExpression(expr1Text, date, valueType);
      Double expr2Value = calculateExpression(expr2Text, date, valueType);

      if (expr1Value.doubleValue() <= expr2Value.doubleValue()) {
         return expr1Value;
      }

      return expr2Value;
   }

   private void parseExpr1(FormulaReader formulaReader) throws KBIComputeException {

      StringBuilder temp = new StringBuilder();

      boolean parsedOK = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == '@') {
            temp.append(parseSubFunction(formulaReader));
         }
         else if (ch == ',') {
            parsedOK = true;
            break;
         }
         else {
            temp.append(ch);
         }
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "The function has an incorrect number of parameters.");
      }

      expr1Text = temp.toString();
   }

   private void parseExpr2(FormulaReader formulaReader) throws KBIComputeException {

      StringBuilder temp = new StringBuilder();

      boolean parsedOK = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == '@') {
            temp.append(parseSubFunction(formulaReader));
         }
         else if (ch == ')') {
            parsedOK = true;
            break;
         }
         else {
            temp.append(ch);
         }
      }

      if (!parsedOK) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the closing parenthesis for the function parameters.");
      }

      expr2Text = temp.toString();
   }

   private String parseSubExpression(FormulaReader formulaReader) throws KBIComputeException {

      StringBuilder temp = new StringBuilder();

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

      return temp.toString();
   }

   private String expr1Text;
   private String expr2Text;
}
