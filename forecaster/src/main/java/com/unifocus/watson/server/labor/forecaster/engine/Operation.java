package com.unifocus.watson.server.labor.forecaster.engine;

/**
 * This class is the base of all operation classes.
 */
public abstract class Operation {

   public static boolean isOperation(char ch) {

      if (ch == '+' || ch == '-' || ch == '*' || ch == '/' || ch == '%') {
         return true;
      }
      else {
         return false;
      }
   }

   public static Operation newOperation(char operator) {

      Operation result = null;

      if (operator == '+') {
         result = new AddOperation();
      }
      else if (operator == '-') {
         result = new SubtractOperation();
      }
      else if (operator == '*') {
         result = new MultiplyOperation();
      }
      else if (operator == '/') {
         result = new DivideOperation();
      }
      else if (operator == '%') {
         result = new ModulusOperation();
      }

      return result;
   }

   public boolean isHigherPriority(Operation operation) {

      if (getPriority() > operation.getPriority()) {
         return true;
      }
      else {
         return false;
      }
   }

   public boolean isLowerPriority(Operation operation) {

      if (getPriority() < operation.getPriority()) {
         return true;
      }
      else {
         return false;
      }
   }

   public abstract Double calculate(Double value1, Double value2);

   public abstract int getPriority();

   protected Operation() {

   }
}
