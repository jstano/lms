package com.stano.planner.engine.main


import com.stano.planner.engine.main.loader.PlannerModelLoader
import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.main.saver.ClearDataService
import com.stano.planner.engine.main.saver.ClearDataServiceFactory
import com.stano.planner.engine.main.services.JobLockingService
import com.stano.planner.engine.workcontent.WorkContentPrePostJobHandler
import com.stano.planner.engine.workcontent.WorkContentPrePostJobHandlerFactory
import com.stano.planner.engine.workcontent.WorkContentProcessor
import com.unifocus.framework.joda.JodaUtils
import com.unifocus.framework.daterange.DateRange
import com.stano.planner.util.Progress
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.Property
import spock.lang.Specification

class PlannerServiceTest extends Specification {

   def testExecute() {

      def generateLaborDTO = new GenerateLaborDTO()
      def progress = Mock(Progress)
      def plannerModel = Mock(PlannerModel)
      def property = Mock(Property)
      def laborStructure = Mock(LaborStructure)
      def dateRange = Mock(DateRange)

      plannerModel.getProgress() >> progress
      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED
      plannerModel.getProperty() >> property
      plannerModel.getLaborStructure() >> laborStructure
      plannerModel.getDates() >> dateRange

      def plannerModelLoader = Mock(PlannerModelLoader)
      def clearDataServiceFactory = Mock(ClearDataServiceFactory)
      def clearDataService = Mock(ClearDataService)
      def workContentPrePostJobHandlerFactory = Mock(WorkContentPrePostJobHandlerFactory)
      def workContentPrePostJobHandler = Mock(WorkContentPrePostJobHandler)
      def workContentProcessor = Mock(WorkContentProcessor)
      def jobLockingService = Mock(JobLockingService)

      jobLockingService.createLockRecords(plannerModel.getProperty().getID(),
                                          plannerModel.getLaborStructure().getJobIds(),
                                          JodaUtils.toJavaLocalDate(plannerModel.getDates().getStartDate()),
                                          JodaUtils.toJavaLocalDate(plannerModel.getDates().getEndDate())) >> UUID.randomUUID()

      workContentPrePostJobHandlerFactory.getWorkContentPrePostJobHandler(plannerModel) >> workContentPrePostJobHandler

      PlannerService plannerService = new PlannerService(plannerModelLoader,
                                                         clearDataServiceFactory,
                                                         workContentProcessor,
                                                         workContentPrePostJobHandlerFactory,
                                                         jobLockingService)

      when:
      plannerService.execute(generateLaborDTO, progress)

      then:
      1 * plannerModelLoader.loadInitialReadOnlyValues(generateLaborDTO, progress) >> plannerModel

      then:
      1 * clearDataServiceFactory.getClearDataService(plannerModel) >> clearDataService

      then:
      1 * clearDataService.clearData(plannerModel)

      then:
      1 * workContentPrePostJobHandlerFactory.getWorkContentPrePostJobHandler(plannerModel) >> workContentPrePostJobHandler

      then:
      1 * workContentProcessor.process(plannerModel, workContentPrePostJobHandler)
   }
}
