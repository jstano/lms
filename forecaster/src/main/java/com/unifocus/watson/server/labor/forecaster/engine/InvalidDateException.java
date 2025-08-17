package com.unifocus.watson.server.labor.forecaster.engine;

public class InvalidDateException extends Exception {

   public InvalidDateException(String date, String kbiCode, String msg) {

      super(msg);

      this.date = date;
      this.kbiCode = kbiCode;
   }

   public String getDate() {

      return date;
   }

   public void setDate(String date) {

      this.date = date;
   }

   public String getKbiCode() {

      return kbiCode;
   }

   public void setKbiCode(String kbiCode) {

      this.kbiCode = kbiCode;
   }

   private String date;
   private String kbiCode;
}
