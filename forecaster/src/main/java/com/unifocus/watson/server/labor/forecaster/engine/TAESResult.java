package com.unifocus.watson.server.labor.forecaster.engine;

public class TAESResult {
   private final int forecast;
   private final int trend;

   public TAESResult(int forecast, int trend) {

      this.forecast = forecast;
      this.trend = trend;
   }

   public int getForecast() {

      return forecast;
   }

   public int getTrend() {

      return trend;
   }
}
