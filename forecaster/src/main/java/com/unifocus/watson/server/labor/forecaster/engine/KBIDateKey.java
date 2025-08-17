package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.TDate;

public class KBIDateKey {

   public KBIDateKey(int kbiID, TDate date) {

      this.kbiID = kbiID;
      this.date = date;
   }

   public int getKBIID() {

      return kbiID;
   }

   public TDate getDate() {

      return new TDate(date);
   }

   public int hashCode() {

      StringBuilder builder = new StringBuilder();

      builder.append(kbiID);
      builder.append(":::");
      builder.append(date.getValue());

      return builder.toString().hashCode();
   }

   public boolean equals(Object value) {

      boolean result = false;

      if (value instanceof KBIDateKey) {
         KBIDateKey key = (KBIDateKey)value;

         if (kbiID == key.kbiID && date.equals(key.date)) {
            result = true;
         }
      }

      return result;
   }

   private int kbiID;
   private TDate date;
}
