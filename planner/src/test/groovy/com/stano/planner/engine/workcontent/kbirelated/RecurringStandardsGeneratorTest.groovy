package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.DurationType
import com.stano.planner.engine.entities.FrequencyType
import com.stano.planner.engine.entities.KBI
import com.stano.planner.engine.entities.NonFlowedDistributionMethod
import com.stano.planner.engine.entities.OccurrenceType
import com.stano.planner.engine.entities.RecurringTaskStandard
import com.stano.planner.engine.entities.RecurringVariableWork
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.WorkContentLogDetail
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ForecastStructure
import com.stano.planner.engine.workcontent.kbirelated.distributors.Distributor
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributorFactory
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

import java.time.LocalDate

class RecurringStandardsGeneratorTest extends Specification {
   private static final StandardSet standardSet = new StandardSet(id: 1)

   def "should return the correct Lists based on the configuration"() {

      given: "a KBI"
      def kbi = new KBI()

      and: " standard set"
      def standardSet = new StandardSet(id:5)

      and: "the current Shift Date"
      def shiftDate = LocalDate.of(2015, 2, 9)

      and: "an assignment, with an assignment shift &  detail"
      def assignment = new Assignment()
      def assignmentShift = new AssignmentShift(assignment: assignment)
      def shiftDetail = new AssignmentShiftDetail(assignmentShift: assignmentShift)
      assignmentShift.shiftDetails.add(shiftDetail)
      assignment.shifts.add(assignmentShift)

      and: "a recurring standard for Fixed Work and shift"
      def standard1 = new RecurringTaskStandard(assignment: assignment,
                                                standardSet: standardSet,
                                                initialDate: LocalDate.of(2015, 1,1),
                                               durationType: DurationType.FIXED,
                                               fixedHours: 5,
                                               frequencyType: FrequencyType.DAILY, dailyInterval: 1,
                                               occurrenceType: OccurrenceType.DURING_SHIFT,
                                               occursDuringShift: assignmentShift)

      and: "a recurring standard for Variable work with KBI and shift"
      def standard2 = new RecurringTaskStandard(assignment: assignment,
                                                standardSet: standardSet,
                                                initialDate: LocalDate.of(2015, 1, 1),
                                                kbi: kbi,
                                                durationType: DurationType.VARIABLE,
                                                frequencyType: FrequencyType.DAILY, dailyInterval: 1,
                                                occurrenceType: OccurrenceType.DURING_SHIFT,
                                                occursDuringShift: assignmentShift)

      def recurringVariableWork = new RecurringVariableWork(recurringTaskStandard: standard2, fromVolume: 1, toVolume: Integer.MAX_VALUE,
                                                            baseHours: 3)
      standard2.recurringVariableWorks.add(recurringVariableWork)

      assignment.recurringTaskStandards.addAll([standard1, standard2])


      and: "a mocked out forecast structure"
      def forecastStructure = Mock(ForecastStructure)
      forecastStructure.kbiIsOpen(kbi, standardSet, shiftDate, _) >> true

      and: "a mocked out planner model, which will return a kbi value for a given kbi and date, and a workContentLog"
      def plannerModel = Mock(PlannerModel)
      plannerModel.getStandardSet() >> standardSet
      plannerModel.getKbiValue(kbi, shiftDate) >> 100
      plannerModel.getForecastStructure() >> forecastStructure
      plannerModel.getStandardSet() >> standardSet

      and: "generator parameters setup for the process"
      def generatorParameters = new GeneratorParameters(plannerModel, assignment, null, shiftDate, shiftDetail)

      and: "a mocked out distributorFactory that returns a Mocked out Distributor for Non-Flowed with Even Distribution Method spreader"
      def distributor = Mock(Distributor)
      def distributorFactory = Mock(DistributorFactory)
      distributorFactory.getNonFlowedDistributor(NonFlowedDistributionMethod.BEGINNING) >> distributor

      and: "a recurring standards generator is instantiated, with the mocks applied"
      def generator = new RecurringStandardsGenerator()
      generator.distributorFactory = distributorFactory
      def results = []

      when: "the generator asked to calculate the recurring work"
      def expectedResults = generator.generate(plannerModel, shiftDate, generatorParameters)

      then: "the distributor is called once with the correct total work minutes and returns a list of lists of distribution items"
      1 * distributor.distribute(480, null, generatorParameters) >> results

      and: "a workcontent log is generated once for for each Standard, and once for the total work from all applicable KBIs, with the results logged to it"
      1 * plannerModel.createNewWorkContentLogDetail(standard1) >> new WorkContentLogDetail()
      1 * plannerModel.createNewWorkContentLogDetail(standard2) >> new WorkContentLogDetail()
      1 * plannerModel.createNewNonFlowedWorkContentLogDetail()
      1 * plannerModel.addDistributionListToCurrentWorkLogDetail(results, WorkContentLogDetailArrayType.MINUTES)

      and: "the expectedResults are the results returned from the distributor"
      expectedResults == results
   }
}
