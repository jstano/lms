package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

class SpreadValuesArrayCreator {

   def buildListIncrementsOf5(int size, Integer value) {
      def listOf5MinuteIncrements = []
      for (int ab = 0; ab < size; ab++) {
         listOf5MinuteIncrements.add(value)
      }
      return listOf5MinuteIncrements
   }


   def buildListIncrementsOf10(int size, Integer value) {
      def midnightToSevenAm = []
      for (int ab = 0; ab < size; ab++) {
         midnightToSevenAm.add(value)
      }
      return midnightToSevenAm
   }

   def buildListIncrementsOf15(int size, Integer value) {
      def midnightToSevenAm = []
      for (int ab = 0; ab < size; ab++) {
         midnightToSevenAm.add(value + "," + value + "," + value)
      }
      return midnightToSevenAm
   }

   def buildListIncrementsOf30(int size, Integer value) {
      def midnightToSevenAm = []
      for (int ab = 0; ab < size; ab++) {
         midnightToSevenAm.add(value + "," + value + "," + value + "," + value + "," + value + "," + value)
      }
      return midnightToSevenAm
   }

}
