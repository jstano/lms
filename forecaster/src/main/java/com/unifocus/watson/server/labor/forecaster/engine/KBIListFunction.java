package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

import java.util.Iterator;
import java.util.List;

/**
 * This class implements the function that operate of a list of kbis.
 */
public abstract class KBIListFunction extends Function {

   public KBIListFunction(KBIFormula formula) throws KBIComputeException {

      super(formula);
   }

   public Double getKBITotal(TDate date, int dayOffset, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      double result = 0.0;

      if (kbiIDs != null) {
         Iterator kbiIterator = kbiIDs.iterator();

         while (kbiIterator.hasNext()) {
            Integer kbiID = (Integer)kbiIterator.next();

            KBI kbi = formula.getKBIList().getKBI(kbiID.intValue());

            if (kbi != null) {
               TDate dateToRead = new TDate(date, dayOffset);

               formula.getKBIReaderWriter().checkPeriodForDate(dateToRead, kbi);

               Double value = formula.getKBIReaderWriter().readKBIOverrideValue(kbi, dateToRead);

               if (value == null) {
                  value = formula.getKBIReaderWriter().readKBIValue(kbi, dateToRead, valueType);
               }

               if (value != null) {
                  result += value.doubleValue();
               }
            }
            else {
               throw new KBIComputeException(formula.kbi.getCode(), "Unable to find the KBI " + kbiID + " in the database.");
            }
         }
      }

      return new Double(result);
   }

   protected List kbiIDs;
}
