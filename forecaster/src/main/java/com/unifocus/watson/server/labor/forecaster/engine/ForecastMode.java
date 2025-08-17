package com.unifocus.watson.server.labor.forecaster.engine;

public class ForecastMode {

   public static final ForecastMode ROOMS = new ForecastMode("RMS", false);
   public static final ForecastMode REVENUE = new ForecastMode("REV", false);
   public static final ForecastMode UPDATE_SYS = new ForecastMode("UPS", true);
   public static final ForecastMode UPDATE_FST = new ForecastMode("UPF", true);
   public static final ForecastMode UPDATE_ACT = new ForecastMode("UPA", true);
   public static final ForecastMode ACTUAL = new ForecastMode("ACT", false);

   private final String code;
   private final boolean isUpdate;

   public String getCode() {

      return code;
   }

   public static ForecastMode fromCode(String code) {

      switch (code) {
         case "RMS":
            return ForecastMode.ROOMS;
         case "REV":
            return ForecastMode.REVENUE;
         case "UPS":
            return ForecastMode.UPDATE_SYS;
         case "UPF":
            return ForecastMode.UPDATE_FST;
         case "UPA":
            return ForecastMode.UPDATE_ACT;
         case "ACT":
            return ForecastMode.ACTUAL;
         default:
            throw new IllegalArgumentException("The code '" + code + "' is not a valid Forecast Mode code.");
      }

   }

   /**
    * Return true if this is an update mode.
    */
   public boolean isUpdate() {

      return isUpdate;
   }

   public String toString() {

      return code;
   }

   private ForecastMode(String code, boolean isUpdate) {

      this.code = code;
      this.isUpdate = isUpdate;
   }
}
