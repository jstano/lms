package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentMinMaxCoverage
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.PlannerArraySizeConstants
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.util.TIntPair
import spock.lang.Specification

import java.time.LocalDate

public class AssignmentMinMaxCoverageFilterTest extends Specification {

   def assignmentMinMaxCoverageFilter
   def plannerSettings = Mock(PlannerSettings)
   def assignment = Mock(Assignment)
   def shiftDate1 = LocalDate.of(2013, 10, 15)
   def shiftDate2 = LocalDate.of(2013, 10, 16)
   def shiftDate3 = LocalDate.of(2013, 10, 17)
   def plannerModel = Mock(PlannerModel)
   def standardSet = Mock(StandardSet)
   def environments = Mock(Environments)
   def environment1 = Mock(Environment)
   def environment2 = Mock(Environment)
   def environment3 = Mock(Environment)
   def generatorParameters = Mock(GeneratorParameters)


   def setup() {

      plannerModel.getStandardSet() >> standardSet
      plannerModel.getEnvironments() >> environments
      environments.getEnvironmentForDate(shiftDate1) >> environment1
      environments.getEnvironmentForDate(shiftDate2) >> environment2
      environments.getEnvironmentForDate(shiftDate3) >> environment3

      generatorParameters.getShiftDate() >> shiftDate1
      generatorParameters.getAssignment() >> assignment
      generatorParameters.plannerSettings >> plannerSettings
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getStandardSet() >> standardSet
   }


   def testGetMinMaxCoverage() {

      def assignmentMinMaxCoverage1 = Mock(AssignmentMinMaxCoverage)
      assignmentMinMaxCoverage1.getStandardSet() >> standardSet
      assignmentMinMaxCoverage1.getEnvironment() >> environment1
      def assignmentMinMaxCoverage2 = Mock(AssignmentMinMaxCoverage)
      assignmentMinMaxCoverage2.getStandardSet() >> standardSet
      assignmentMinMaxCoverage2.getEnvironment() >> environment2
      def assignmentMinMaxCoverage3 = Mock(AssignmentMinMaxCoverage)
      assignmentMinMaxCoverage3.getStandardSet() >> standardSet
      assignmentMinMaxCoverage3.getEnvironment() >> environment3

      def dayOneMinMax1 = listOneDayStaffValues(1, 2)
      def dayOneMinMax2 = listOneDayStaffValues(3, 4)
      def dayOneMinMax3 = listOneDayStaffValues(5, 6)

      assignmentMinMaxCoverage1.getStaffValues() >> dayOneMinMax1
      assignmentMinMaxCoverage2.getStaffValues() >> dayOneMinMax2
      assignmentMinMaxCoverage3.getStaffValues() >> dayOneMinMax3

      def assignmentMinMaxCoverages = [assignmentMinMaxCoverage1, assignmentMinMaxCoverage2, assignmentMinMaxCoverage3]
      assignment.getAssignmentMinMaxCoverages() >> assignmentMinMaxCoverages
      assignmentMinMaxCoverageFilter = new AssignmentMinMaxCoverageFilter()

      when:
      def result = assignmentMinMaxCoverageFilter.getMinMaxCoverage(generatorParameters)

      then:
      result.size() == PlannerArraySizeConstants.TWODAYSOF5
      result[0..287] == dayOneMinMax1
      result[288..575] == dayOneMinMax2
   }

   def testGetMinMaxCoverageWithNullMinMaxInMiddle() {

      def assignmentMinMaxCoverage1 = Mock(AssignmentMinMaxCoverage)
      assignmentMinMaxCoverage1.getStandardSet() >> standardSet
      assignmentMinMaxCoverage1.getEnvironment() >> environment1
      def assignmentMinMaxCoverage3 = Mock(AssignmentMinMaxCoverage)
      assignmentMinMaxCoverage3.getStandardSet() >> standardSet
      assignmentMinMaxCoverage3.getEnvironment() >> environment3

      def dayOneMinMax1 = listOneDayStaffValues(1, 2)
      def dayOneMinMax3 = listOneDayStaffValues(5, 6)
      def dayOneMinMax0 = listOneDayStaffValues(0, 0)
      assignmentMinMaxCoverage1.getStaffValues() >> dayOneMinMax1
      assignmentMinMaxCoverage3.getStaffValues() >> dayOneMinMax3

      def assignmentMinMaxCoverages = [assignmentMinMaxCoverage1, assignmentMinMaxCoverage3]
      assignment.getAssignmentMinMaxCoverages() >> assignmentMinMaxCoverages
      assignmentMinMaxCoverageFilter = new AssignmentMinMaxCoverageFilter()

      when:
      def result = assignmentMinMaxCoverageFilter.getMinMaxCoverage(generatorParameters)

      then:
      result.size() == PlannerArraySizeConstants.TWODAYSOF5
      result[0..287] == dayOneMinMax1
      result[288..575] == dayOneMinMax0
   }


   def listOneDayStaffValues(min, max) {
      def staffValues = []
      (1..288).each { staffValues.add(new TIntPair(min, max)) }
      return staffValues
   }


}
