package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

public class InputKBI extends KBI {

   /**
    * Create an empty InputKBI object.
    */
   public InputKBI() {

   }

   /**
    * These are entered from the user interface and placed into the estimated value. No computation
    * is needed the estValue is returned and stored into the appropriate columns in the KBIStat table
    */
   public Double computeValue(TDate date, KBIStatType valueType) throws KBIComputeException, DataAccessException {

      return kbiReaderWriter.computeInputKBI(this, date, valueType);
   }
}
