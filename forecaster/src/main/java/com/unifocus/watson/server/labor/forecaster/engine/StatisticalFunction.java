package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

import java.util.ArrayList;
import java.util.List;

/**
 * This class implements the PastAverage function.
 * The syntax for this function is:
 *
 * @STAT(#kbi_code,type,#kbi_code,type,...) The type is one of (I,A,S).
 */
public class StatisticalFunction extends Function {

   public StatisticalFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException {

      super(formula);

      boolean continueParsing = parseRelatedKBIs(formulaReader);

      while (continueParsing) {
         continueParsing = parseRelatedKBIs(formulaReader);
      }
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException {

      return new Double(0.0);
   }

   private boolean parseRelatedKBIs(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      // skip until we find a starting # symbol for a kbi
      boolean foundParen = false;
      boolean foundKBI = false;
      boolean foundOpType = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == '#') {
            foundKBI = true;
            break;
         }
      }

      if (!foundKBI) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the starting # symbol for the kbi.");
      }

      // loop until we find a comma
      foundKBI = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ',' || ch == ')') {
            foundKBI = true;

            if (ch == ')') {
               foundParen = true;
            }

            break;
         }

         temp.append(ch);
      }

      if (!foundKBI) {
         throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the end of the kbi.");
      }

      // get the kbi code
      String kbiCode = temp.toString();
      StatOpType opType = StatOpType.INDEPENDENT;

      if (!foundParen) {
         temp.setLength(0);

         // loop until we find a comma or parenthesis
         while (formulaReader.hasNext()) {
            char ch = formulaReader.next();

            if (ch == ',' || ch == ')') {
               foundKBI = true;

               if (ch == ')') {
                  foundParen = true;
               }

               break;
            }

            temp.append(ch);
         }

         opType = StatOpType.getStatOpType(temp.toString());
      }

      relatedKBIList.add(new StatRelatedKBI(getKBIList().getKBI(kbiCode).getId(), opType));

      return !foundParen;
   }

   private List relatedKBIList = new ArrayList();
}
