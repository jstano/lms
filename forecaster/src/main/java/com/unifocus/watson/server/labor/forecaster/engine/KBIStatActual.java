package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.TDate;

public class KBIStatActual {

   private final TDate statDate;
   private final Integer actualValue;

   public KBIStatActual(TDate statDate, Integer actualValue) {

      this.statDate = statDate;
      this.actualValue = actualValue;
   }

   public TDate getStatDate() {

      return statDate;
   }

   public Integer getActualValue() {

      return actualValue;
   }
}
