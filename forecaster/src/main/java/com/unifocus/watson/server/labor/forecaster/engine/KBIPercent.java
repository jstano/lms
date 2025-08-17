package com.unifocus.watson.server.labor.forecaster.engine;

public class KBIPercent implements java.io.Serializable {

   public KBIPercent() {

   }

   public KBIPercent(int kbiID, int periodNo) {

      this.kbiID = kbiID;
      this.periodNo = periodNo;

      percents[0] = 0.0;
      percents[1] = 0.0;
      percents[2] = 0.0;
      percents[3] = 0.0;
      percents[4] = 0.0;
      percents[5] = 0.0;
      percents[6] = 0.0;
   }

   public int getKBIID() {

      return kbiID;
   }

   public void setKBIID(int value) {

      kbiID = value;
   }

   public int getPeriodNo() {

      return periodNo;
   }

   public void setPeriodNo(int value) {

      periodNo = value;
   }

   public double getPercent(int dayNo) {

      return percents[dayNo];
   }

   public void setPercent(int dayNo, double value) {

      percents[dayNo] = value;
   }

   private int kbiID;
   private int periodNo;
   private double[] percents = new double[7];
}
