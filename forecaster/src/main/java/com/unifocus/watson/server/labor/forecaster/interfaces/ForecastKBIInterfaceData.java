package com.unifocus.watson.server.labor.forecaster.interfaces;

import com.unifocus.tbx.core.TDate;

import java.io.Serializable;

public class ForecastKBIInterfaceData implements Serializable {

   public ForecastKBIInterfaceData() {

   }

   public TDate getStatDate() {

      return statDate;
   }

   public void setStatDate(TDate statDate) {

      this.statDate = statDate;
   }

   public int getValue() {

      return value;
   }

   public void setValue(int value) {

      this.value = value;
   }

   public String getExternalRefCode() {

      return externalRefCode;
   }

   public void setExternalRefCode(String externalRefCode) {

      this.externalRefCode = externalRefCode;
   }

   private TDate statDate;
   private int value;
   private String externalRefCode;
}
