/*
 * DateEnvIDPair.java
 *
 * Created on October 16, 2002, 11:04 AM
 */

package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.TDate;

public class DateEnvIDPair {

   /**
    * Creates a new instance of DateEnvIDPair
    */
   public DateEnvIDPair() {

      valid = false;
   }

   /**
    * Creates a new instance of DateEnvIDPair
    */
   public DateEnvIDPair(int envID) {

      this.envID = envID;
      valid = false;
   }

   public DateEnvIDPair(TDate date, int envID) {

      this.date = date;
      this.envID = envID;
      valid = true;
   }

   public void setDate(TDate date) {

      this.date = date;

      if (envID >= 0) {
         valid = true;
      }
   }

   public TDate getDate() {

      return date;
   }

   public void setEnvID(int envID) {

      this.envID = envID;

      if (date != null) {
         valid = true;
      }
   }

   public int getEnvID() {

      return envID;
   }

   public void setValid(boolean isValid) {

      this.valid = isValid;
   }

   public boolean isValid() {

      return valid;
   }

   private TDate date;
   private int envID = -1;
   private boolean valid;
}
