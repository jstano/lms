/*
 * KBIStatType.java
 *
 * Created on March 7, 2002, 6:47 AM
 */

package com.unifocus.watson.server.labor.forecaster.engine;

/**
 * @author jstano
 */
public enum KBIStatType {
   ESTIMATED("EST"),
   FORECASTED("FST"),
   ADJUSTED("ADJ"),
   ACTUAL("ACT");

   /**
    * Return a KBIStatType object given a code.
    */
   public static KBIStatType getStatType(String statTypeCode) {

      KBIStatType result = null;

      for (KBIStatType type : values()) {
         if (type.code.equals(statTypeCode)) {
            result = type;
            break;
         }
      }

      if (result == null) {
         throw new IllegalArgumentException("The StatTypeCode is not valid.");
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

   private KBIStatType(String code) {

      this.code = code;
   }

   private final String code;
}
