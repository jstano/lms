package com.stano.planner.engine.main;

import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.main.loader.PlannerModelLoader;
import com.stano.planner.engine.main.saver.ClearDataService;
import com.stano.planner.engine.main.saver.ClearDataServiceFactory;
import com.stano.planner.engine.main.services.JobLockingService;
import com.stano.planner.engine.workcontent.WorkContentPrePostJobHandler;
import com.stano.planner.engine.workcontent.WorkContentPrePostJobHandlerFactory;
import com.stano.planner.engine.workcontent.WorkContentProcessor;
import com.stano.planner.util.Progress;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@Transactional
public class PlannerService {

   private final PlannerModelLoader plannerModelLoader;
   private final ClearDataServiceFactory clearDataServiceFactory;
   private final WorkContentProcessor workContentProcessor;
   private final WorkContentPrePostJobHandlerFactory workContentPrePostJobHandlerFactory;
   private final JobLockingService jobLockingService;

   @Autowired
   public PlannerService(PlannerModelLoader plannerModelLoader,
                         ClearDataServiceFactory clearDataServiceFactory,
                         WorkContentProcessor workContentProcessor,
                         WorkContentPrePostJobHandlerFactory workContentPrePostJobHandlerFactory,
                         JobLockingService jobLockingService) {

      this.plannerModelLoader = plannerModelLoader;
      this.clearDataServiceFactory = clearDataServiceFactory;
      this.workContentProcessor = workContentProcessor;
      this.workContentPrePostJobHandlerFactory = workContentPrePostJobHandlerFactory;
      this.jobLockingService = jobLockingService;
   }

   private static final Logger LOGGER = LoggerFactory.getLogger(PlannerService.class);


   public void execute(GenerateLaborDTO generateLaborDTO, Progress progress) {

      progress.setMessage("Started generating labor");
      LOGGER.info("Starting to generate labor..");
      PlannerModel plannerModel = plannerModelLoader.loadInitialReadOnlyValues(generateLaborDTO, progress);
      plannerModelLoader.loadInitialMutableData(generateLaborDTO, plannerModel);
      clearData(plannerModel);
      plannerModelLoader.loadData(generateLaborDTO, plannerModel);
      WorkContentPrePostJobHandler workContentPrePostJobHandler = workContentPrePostJobHandlerFactory.getWorkContentPrePostJobHandler(plannerModel);

      UUID uuid = null;
      if (plannerModel.getPlannerMode() != PlannerMode.STANDARD) {
         uuid = jobLockingService.createLockRecords(plannerModel.getProperty().getId(),
                                                    plannerModel.getLaborStructure().getJobIds(),
                                                    plannerModel.getDates().getStartDate(),
                                                    plannerModel.getDates().getEndDate());
      }

      try {
         workContentProcessor.process(plannerModel, workContentPrePostJobHandler);
         progress.finish("Finished generating labor");
         LOGGER.info("Finished generating labor..");
      }
      finally {
         if (uuid != null) {
            jobLockingService.removeLockRecords(uuid);
         }
      }
   }

   private void clearData(PlannerModel plannerModel) {

      ClearDataService clearDataService = clearDataServiceFactory.getClearDataService(plannerModel);

      if (clearDataService != null) {
         plannerModel.getProgress().setMessage("Clearing data");
         clearDataService.clearData(plannerModel);
      }
   }
}
