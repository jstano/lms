package com.unifocus.watson.server.labor.forecaster.engine;

/**
 * This class implements the add operation.
 */
class AddOperation extends Operation {

   public Double calculate(Double value1, Double value2) {

      return new Double(value1.doubleValue() + value2.doubleValue());
   }

   public int getPriority() {

      return 1;
   }
}
