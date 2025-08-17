package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

/**
 * This class implements the GuestsTotal function.
 * The syntax fvor this function is:
 *
 * @GUESTSTTL(segment_type,day_offset) segment_types: ALL,TRANSIENT,GROUP,CONTRACT,CASINO
 */
public class GuestsTotalFunction extends MarketSegmentTotalFunction {

   public GuestsTotalFunction(KBIFormula formula, FormulaReader formulaReader) throws KBIComputeException {

      super(formula, formulaReader);
   }

   public Double calculate(TDate date, KBIStatType valueType) throws DataAccessException, KBIComputeException, InvalidDateException {

      return getMarketSegmentTotal("G", date, valueType);
   }
}
