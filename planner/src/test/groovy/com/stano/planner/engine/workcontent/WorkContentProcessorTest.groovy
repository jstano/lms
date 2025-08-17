package com.stano.planner.engine.workcontent

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.workcontent.generator.StandardTypeGeneratorFactory
import com.stano.planner.engine.workcontent.utlities.EffectiveDateFilter
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.util.Progress
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.StandardType
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.entities.PlannerSettings
import java.time.LocalDate
import spock.lang.Specification

public class WorkContentProcessorTest extends Specification {

   def testDate = LocalDate.of()
   def testDates = ArbitraryDateRange.of(testDate, testDate.plusDays(2))

   def property = new Property(id: 32)
   def job = Mock(Assignment)
   def assignment = Mock(Assignment)
   def subAssignment = Mock(Assignment)
   def standardSet = Mock(StandardSet)
   def workContentPrePostJobHandler = Mock(WorkContentPrePostJobHandler)
   def laborStructure = Mock(LaborStructure)
   def plannerSettings = Mock(PlannerSettings)
   def effectiveDateFilter = Mock(EffectiveDateFilter)
   def plannerModel = new PlannerModel(property: property,
                                       plannerMode: PlannerMode.PROJECTED,
                                       dates: testDates,
                                       laborStructure: laborStructure,
                                       standardSet: standardSet,
                                       standardSetOnHighestDynamicRange: standardSet,
                                       dynamicStandardSetsMode: false,
                                       progress: Mock(Progress))

   def setup() {
      job.getAssignments() >> [assignment]
      job.isJob() >> true
      assignment.getAssignments() >> [subAssignment]
      subAssignment.getAssignments() >> []
      laborStructure.getJobs() >> [job]
      laborStructure.getAssignmentPlannerSettings(job, standardSet) >> plannerSettings
      laborStructure.getAssignmentPlannerSettings(assignment, standardSet) >> plannerSettings
      laborStructure.getAssignmentPlannerSettings(subAssignment, standardSet) >> plannerSettings
      effectiveDateFilter.isEffective(*_) >> true
   }

   def "process for fixed standard set"() {
      plannerModel.dynamicStandardSetsMode = false
      plannerModel.propertyDataEnabledDynamicStandardSets = false
      plannerSettings.getStandardType() >> StandardType.NONE
      def standardTypeGenerator = Mock(StandardTypeGenerator)
      def standardTypeGeneratorFactory = Mock(StandardTypeGeneratorFactory)
      standardTypeGeneratorFactory.getGenerator(StandardType.NONE) >> standardTypeGenerator

      def workContentProcessor = new WorkContentProcessor()
      workContentProcessor.standardTypeGeneratorFactory = standardTypeGeneratorFactory
      workContentProcessor.effectiveDateFilter = effectiveDateFilter

      when:
      workContentProcessor.process(plannerModel, workContentPrePostJobHandler)

      then:
      1 * workContentPrePostJobHandler.clearDataForJob(plannerModel, job);

      then:
      1 * workContentPrePostJobHandler.preGenerateJob(plannerModel, job);

      then:
      1 * standardTypeGenerator.generate(job, plannerModel, plannerSettings)

      then:
      1 * standardTypeGenerator.generate(assignment, plannerModel, plannerSettings)

      then:
      1 * standardTypeGenerator.generate(subAssignment, plannerModel, plannerSettings)

      then:
      1 * workContentPrePostJobHandler.postGenerateJob(plannerModel, job);

      then:
      plannerModel.getStandardSetUtilizedLog().size() == 0
   }

   def "process for Dynamic standard set, utilized log should only include rows for the Job, not the assignments"() {
      plannerSettings.getStandardType() >> StandardType.NONE
      plannerModel.dynamicStandardSetsMode = true
      plannerModel.propertyDataEnabledDynamicStandardSets = true
      def standardTypeGenerator = Mock(StandardTypeGenerator)
      def standardTypeGeneratorFactory = Mock(StandardTypeGeneratorFactory)
      standardTypeGeneratorFactory.getGenerator(StandardType.NONE) >> standardTypeGenerator

      def workContentProcessor = new WorkContentProcessor()
      workContentProcessor.standardTypeGeneratorFactory = standardTypeGeneratorFactory
      workContentProcessor.effectiveDateFilter = effectiveDateFilter

      when:
      workContentProcessor.process(plannerModel, workContentPrePostJobHandler)

      then:
      1 * workContentPrePostJobHandler.clearDataForJob(plannerModel, job);

      then:
      1 * workContentPrePostJobHandler.preGenerateJob(plannerModel, job);

      then:
      1 * standardTypeGenerator.generate(job, testDate, plannerModel, plannerSettings)
      1 * standardTypeGenerator.generate(job, testDate.plusDays(1), plannerModel, plannerSettings)
      1 * standardTypeGenerator.generate(job, testDate.plusDays(2), plannerModel, plannerSettings)

      then:
      1 * standardTypeGenerator.generate(assignment, testDate, plannerModel, plannerSettings)
      1 * standardTypeGenerator.generate(assignment, testDate.plusDays(1), plannerModel, plannerSettings)
      1 * standardTypeGenerator.generate(assignment, testDate.plusDays(2), plannerModel, plannerSettings)

      then:
      1 * standardTypeGenerator.generate(subAssignment, testDate, plannerModel, plannerSettings)
      1 * standardTypeGenerator.generate(subAssignment, testDate.plusDays(1), plannerModel, plannerSettings)
      1 * standardTypeGenerator.generate(subAssignment, testDate.plusDays(2), plannerModel, plannerSettings)

      then:
      1 * workContentPrePostJobHandler.postGenerateJob(plannerModel, job);

      then:
      plannerModel.getStandardSetUtilizedLog().size() == 3
      plannerModel.getStandardSetUtilizedLog().every({it.assignmentId == job.ID})
   }

   def "Use KBI-related generator when generating from Budgeter with Event-related job"() {
      def kbiRelatedGenerator = Mock(StandardTypeGenerator)
      def standardTypeGeneratorFactory = Mock(StandardTypeGeneratorFactory)
      standardTypeGeneratorFactory.getGenerator(StandardType.KBI_RELATED) >> kbiRelatedGenerator
      standardTypeGeneratorFactory.getGenerator(StandardType.EVENT_RELATED) >> Mock(StandardTypeGenerator)
      standardTypeGeneratorFactory.getGenerator(StandardType.NONE) >> Mock(StandardTypeGenerator)
      plannerSettings.getStandardType() >> standardType
      plannerModel.plannerMode = plannerMode
      def workContentProcessor = new WorkContentProcessor()
      workContentProcessor.standardTypeGeneratorFactory = standardTypeGeneratorFactory
      workContentProcessor.effectiveDateFilter = effectiveDateFilter

      when:
      workContentProcessor.process(plannerModel, workContentPrePostJobHandler)

      then:
      (shouldUseKBIRelatedGenerator ? 1 : 0) * kbiRelatedGenerator.generate(job, plannerModel, plannerSettings)

      where:
      plannerMode           | standardType               | shouldUseKBIRelatedGenerator
      PlannerMode.PROJECTED | StandardType.NONE          | false
      PlannerMode.PROJECTED | StandardType.EVENT_RELATED | false
      PlannerMode.BUDGET    | StandardType.NONE          | false
      PlannerMode.BUDGET    | StandardType.EVENT_RELATED | true
   }
}
