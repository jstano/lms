/*
 * KBIType.java
 *
 * Created on March 7, 2002, 6:47 AM
 */

package com.unifocus.watson.server.labor.forecaster.engine;

/**
 * @author jstano
 */
public enum KBIType {
   INPUT("I"),
   CALCULATED("C"),
   STATISTICAL("S"),
   PERCENT_OF_BASE("P");

   /**
    * Return a KBIType object given a code.
    */
   public static KBIType getKBIType(String kbiTypeCode) {

      KBIType result = null;

      for (KBIType type : values()) {
         if (type.code.equals(kbiTypeCode)) {
            result = type;
            break;
         }
      }

      if (result == null) {
         throw new IllegalArgumentException("The KBITypeCode is not valid.");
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

   private KBIType(String code) {

      this.code = code;
   }

   private final String code;
}
