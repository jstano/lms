package com.unifocus.watson.server.labor.forecaster.engine;

/**
 * This class implements the subtract operation.
 */
class SubtractOperation extends Operation {

   public Double calculate(Double value1, Double value2) {

      return new Double(value1.doubleValue() - value2.doubleValue());
   }

   public int getPriority() {

      return 2;
   }
}
