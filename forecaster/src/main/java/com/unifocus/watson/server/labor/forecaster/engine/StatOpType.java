/*
 * StatOpType.java
 *
 * Created on March 7, 2002, 6:47 AM
 */

package com.unifocus.watson.server.labor.forecaster.engine;

/**
 * @author jstano
 */
public enum StatOpType {
   INDEPENDENT("I"),
   ADD("A"),
   SUBTRACT("S");

   /**
    * Return a StatOpType object given a code.
    */
   public static StatOpType getStatOpType(String kbiTypeCode) {

      StatOpType result = null;

      for (StatOpType type : values()) {
         if (type.code.equals(kbiTypeCode)) {
            result = type;
            break;
         }
      }

      if (result == null) {
         throw new IllegalArgumentException("The StatOpTypeCode is not valid.");
      }

      return result;
   }

   /**
    * Get the code for the stat type.
    */
   public String getCode() {

      return code;
   }

   /**
    * Return the name of the stat type.
    */
   public String toString() {

      return code;
   }

   private StatOpType(String code) {

      this.code = code;
   }

   private final String code;
}
