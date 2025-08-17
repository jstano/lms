package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.ICode;

public enum StatKBIType implements ICode {
   TAES("T"),
   REGRESSION("R");

   /**
    * Return an object given a code.
    */
   public static StatKBIType getValue(String code) {

      StatKBIType result = null;

      for (StatKBIType type : values()) {
         if (type.code.equals(code)) {
            result = type;
            break;
         }
      }

      if (result == null) {
         throw new IllegalArgumentException("The code is not valid.");
      }

      return result;
   }

   /**
    * Return the list of valid objects.
    */
   public static java.util.List getValues() {

      return java.util.Arrays.asList(values());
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

   private StatKBIType(String code) {

      this.code = code;
   }

   private final String code;
}
