package com.unifocus.watson.server.labor.forecaster.engine;

public class KBIComputeException extends Exception {

   public KBIComputeException(String kbiCode, String msg) {

      super(msg);

      this.kbiCode = kbiCode;
   }

   public String getKBICode() {

      return kbiCode;
   }

   private String kbiCode;
}
