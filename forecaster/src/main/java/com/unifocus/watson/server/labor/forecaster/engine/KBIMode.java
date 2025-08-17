/*
 * KBIClass.java
 *
 * Created on March 7, 2002, 6:47 AM
 */

package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.ICodeNamePair;

import java.util.Arrays;
import java.util.List;

public enum KBIMode implements ICodeNamePair {
   BUDGET("B", "Budget"),
   LABOR("L", "Labor");

   /**
    * Get the KBIMode from the specified code.
    *
    * @param code The code for the mode.
    * @return The KBIMode object
    */
   public static KBIMode getValue(String code) {

      for (KBIMode value : values()) {
         if (value.code.equals(code)) {
            return value;
         }
      }

      throw new IllegalArgumentException("The code is not valid.");
   }

   /**
    * Return the list of valid values.
    */
   public static List getValues() {

      return Arrays.asList(values());
   }

   /**
    * Get the code for the type.
    */
   public String getCode() {

      return code;
   }

   /**
    * Get the name for the type.
    */
   public String getName() {

      return name;
   }

   /**
    * Return the name of the type.
    */
   public String toString() {

      return name;
   }

   private KBIMode(String code, String name) {

      this.code = code;
      this.name = name;
   }

   private final String code;
   private final String name;
}
