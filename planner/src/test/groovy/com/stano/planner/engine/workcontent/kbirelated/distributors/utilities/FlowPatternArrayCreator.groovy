package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.FlowPattern
import com.stano.planner.engine.entities.FlowPatternPeriod

/**
 * Utility testing class to build a variety of flow patterns with periods for a 24 hour span.  The lists will only have values from 5 am to 11 am
 * to match
 * acceptance criteria
 */
public class FlowPatternArrayCreator {


   def buildFlowPatternFor30MinutesForRQ813() {
      def flowPattern = new FlowPattern()
      flowPattern.setName("Testing 30 minute periods")

      def earlyList = buildEmptyFlowPatternPeriod(10)
      flowPattern.getFlowPatternPeriod().addAll(earlyList)

      def workPercentages5to11 = buildPopulatedFlowPeriods([5, 8, 10, 15, 15, 20, 19, 18, 14, 15, 10])
      flowPattern.getFlowPatternPeriod().addAll(workPercentages5to11)

      def lateList = buildEmptyFlowPatternPeriod(26)
      flowPattern.getFlowPatternPeriod().addAll(lateList)
      return flowPattern

   }

   def buildFlowPattenForHour() {
      def flowPattern = new FlowPattern()
      flowPattern.setName("Testing 60 minute periods")

      def earlyList = buildEmptyFlowPatternPeriod(5)
      flowPattern.getFlowPatternPeriod().addAll(earlyList)

      def workPercentages5to11 = buildPopulatedFlowPeriods([13, 25, 35, 37, 29, 10])
      flowPattern.getFlowPatternPeriod().addAll(workPercentages5to11)

      def lateList = buildEmptyFlowPatternPeriod(13)
      flowPattern.getFlowPatternPeriod().addAll(lateList)
      return flowPattern
   }


   def buildFlowPattenFor30Minutes() {
      def flowPattern = new FlowPattern()
      flowPattern.setName("Testing 30 minute periods")

      def earlyList = buildEmptyFlowPatternPeriod(10)
      flowPattern.getFlowPatternPeriod().addAll(earlyList)

      def workPercentages5to11 = buildPopulatedFlowPeriods([13, 14, 25, 26, 35, 36, 37, 38, 29, 30, 10, 11])
      flowPattern.getFlowPatternPeriod().addAll(workPercentages5to11)

      def lateList = buildEmptyFlowPatternPeriod(26)
      flowPattern.getFlowPatternPeriod().addAll(lateList)
      return flowPattern
   }

   def buildFlowPattenFor15Minutes() {
      def flowPattern = new FlowPattern()
      flowPattern.setName("Testing 15 minute periods")

      def earlyList = buildEmptyFlowPatternPeriod(20)
      flowPattern.getFlowPatternPeriod().addAll(earlyList)

      def workPercentages5to11 = buildPopulatedFlowPeriods([13, 14, 25, 26, 35, 36, 37, 38, 29, 30, 10, 11, 13, 14, 25, 26, 35, 36, 37, 38, 29, 30,
                                                            10, 11])
      flowPattern.getFlowPatternPeriod().addAll(workPercentages5to11)

      def lateList = buildEmptyFlowPatternPeriod(52)
      flowPattern.getFlowPatternPeriod().addAll(lateList)
      return flowPattern
   }

   def buildFlowPattenFor10Minutes() {
      def flowPattern = new FlowPattern()
      flowPattern.setName("Testing 10 minute periods")

      def earlyList = buildEmptyFlowPatternPeriod(30)
      flowPattern.getFlowPatternPeriod().addAll(earlyList)

      def workPercentages5to11 = buildPopulatedFlowPeriods([13, 14, 25, 26, 35, 36, 37, 38, 29, 30, 10, 11, 13, 14, 25, 26, 35, 36, 37, 38, 29, 30,
                                                            10, 11, 13, 14, 25, 26, 35, 36, 37, 38, 29, 30, 10, 11])
      flowPattern.getFlowPatternPeriod().addAll(workPercentages5to11)

      def lateList = buildEmptyFlowPatternPeriod(78)
      flowPattern.getFlowPatternPeriod().addAll(lateList)
      return flowPattern
   }

   def build30MinuteFlowPatternFrom8amto4pm() {
      def flowPattern = new FlowPattern()
      flowPattern.setName("Testing 15 minute periods")

      def earlyList = buildEmptyFlowPatternPeriod(32)
      flowPattern.getFlowPatternPeriod().addAll(earlyList)

      def workPercentages5to11 = buildPopulatedFlowPeriods([13, 14, 25, 26, 35, 36, 37, 38, 29, 30, 10, 11, 13, 14, 25, 26, 35, 36, 37, 38, 29, 30,
                                                            10, 11])
      flowPattern.getFlowPatternPeriod().addAll(workPercentages5to11)

      def lateList = buildEmptyFlowPatternPeriod(40)
      flowPattern.getFlowPatternPeriod().addAll(lateList)
      return flowPattern

   }


   def buildEmptyFlowPatternPeriod(int desiredQuantity) {
      def result = []

      for (int aa = 0; aa < desiredQuantity; aa++) {
         def flowPatternPeriod = new FlowPatternPeriod()
         flowPatternPeriod.setID(aa)
         flowPatternPeriod.setFlowPattern(new FlowPattern(name: "Test"))
         flowPatternPeriod.setPatternValue(0.0)


         result.add(flowPatternPeriod)
      }
      return result
   }


   def buildPopulatedFlowPeriods(List<Integer> patternValues) {
      def testFlowPattern = new FlowPattern(name: "Test")
      def result = []
      for (int aa = 0; aa < patternValues.size(); aa++) {
         def flowPatternPeriod = new FlowPatternPeriod()
         flowPatternPeriod.setID(aa)
         flowPatternPeriod.setFlowPattern(testFlowPattern)
         flowPatternPeriod.setPatternValue(patternValues[aa])

         result.add(flowPatternPeriod)
      }
      return result
   }
}
