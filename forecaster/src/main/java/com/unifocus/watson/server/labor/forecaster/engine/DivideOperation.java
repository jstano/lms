package com.unifocus.watson.server.labor.forecaster.engine;

/**
 * This class implements the divide operation.
 */
class DivideOperation extends Operation {

   public Double calculate(Double value1, Double value2) {

      double val1 = value1.doubleValue();
      double val2 = value2.doubleValue();

      if (val1 != 0.0 && val2 != 0.0) {
         return new Double(val1 / val2);
      }
      else {
         return new Double(0.0);
      }
   }

   public int getPriority() {

      return 3;
   }
}
