/*
 * StatRelatedKBI.java
 *
 * Created on May 20, 2002, 6:47 AM
 */

package com.unifocus.watson.server.labor.forecaster.engine;

public class StatRelatedKBI {

   /**
    * Create a StatRelatedKBI object with the specified kbi and optype.
    */
   public StatRelatedKBI(int kbiID, StatOpType opType) {

      this.kbiID = kbiID;
      this.opType = opType;
   }

   /**
    * Get the kbi id.
    */
   public int getKBIID() {

      return kbiID;
   }

   /**
    * Get the optype.
    */
   public StatOpType getOpType() {

      return opType;
   }

   private int kbiID;
   private StatOpType opType;
}
