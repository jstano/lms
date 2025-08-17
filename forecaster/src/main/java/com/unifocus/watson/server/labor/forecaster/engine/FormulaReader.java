package com.unifocus.watson.server.labor.forecaster.engine;

public class FormulaReader {

   public FormulaReader(String text) {

      this.text = text;
   }

   public boolean hasNext() {

      if (index < text.length()) {
         return true;
      }
      else {
         return false;
      }
   }

   public boolean hasPrevious() {

      if (index >= 0) {
         return true;
      }
      else {
         return false;
      }
   }

   public boolean isAfterEnd() {

      if (index >= text.length()) {
         return true;
      }
      else {
         return false;
      }
   }

   public boolean isBeforeStart() {

      if (index < 0) {
         return true;
      }
      else {
         return false;
      }
   }

   public char next() {

      return text.charAt(index++);
   }

   public char previous() {

      return text.charAt(index--);
   }

   public void mark() {

      markIndex = index;
   }

   public void reset() {

      index = markIndex;
   }

   protected String text;
   protected int index;
   protected int markIndex;
}
