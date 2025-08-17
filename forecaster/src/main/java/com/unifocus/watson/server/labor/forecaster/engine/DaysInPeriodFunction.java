package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.watson.budget.data.PeriodDate;
import com.unifocus.watson.budget.data.PeriodDates;

/**
 * This class implements the DaysInPeriod function.
 * The syntax for this function is:
 *
 * @DAYSINPERIOD()
 */
public class DaysInPeriodFunction extends Function {

   public DaysInPeriodFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException, DataAccessException {

      super(formula);
      parseOffset(formulaReader);
      numPeriods = formula.getWatsonData().getProperty().getFinancialYearType().getPeriodCount();
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException {

      Double result = null;

      PeriodDate periodDate = PeriodDates.getInstance(formula.getWatsonData()).getPeriodDate(date.year());

      int period = periodDate.findPeriodNo(date);

      if (period == 0 && periodOffset < 0) {
         periodDate = PeriodDates.getInstance(formula.getWatsonData()).getPeriodDate(date.year() - 1);
         period = periodDate.getNumberPeriods();
      }
      else if (period == periodDate.getNumberPeriods() - 1 && periodOffset > 0) {
         periodDate = PeriodDates.getInstance(formula.getWatsonData()).getPeriodDate(date.year() + 1);
         period = -1;
      }

      if (periodDate != null) {
         result = new Double(periodDate.getNoDays(period + periodOffset));
      }
      else {
         result = new Double(0.0);
      }

      return result;
   }

   private void parseOffset(FormulaReader formulaReader) throws KBIComputeException {

      StringBuffer temp = new StringBuffer();

      boolean hasClose = false;

      while (formulaReader.hasNext()) {
         char ch = formulaReader.next();

         if (ch == ')') {
            hasClose = true;
            break;
         }

         temp.append(ch);
      }

      if (!hasClose) {
         throw new KBIComputeException(formula.kbi.code, "The number of parameters is incorrect");
      }

      try {
         if (temp.length() == 0) {
            periodOffset = 0;
         }
         else {
            periodOffset = Integer.parseInt(temp.toString());
         }

         if (Math.abs(periodOffset) > numPeriods) {
            throw new KBIComputeException(formula.kbi.getCode(), "The offset parameter must be between 0 and " + numPeriods);
         }
      }
      catch (NumberFormatException x) {
         throw new KBIComputeException(formula.kbi.getCode(), "The day offset parameter must be numeric.");
      }
   }

   private int periodOffset;
   private final int numPeriods;
}
