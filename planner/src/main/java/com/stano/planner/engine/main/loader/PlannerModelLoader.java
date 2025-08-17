package com.stano.planner.engine.main.loader;

import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.entities.PropertyDataKey;
import com.stano.planner.engine.main.GenerateLaborDTO;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.loader.actualflows.ActualFlowPatternLoader;
import com.stano.planner.engine.main.loader.dynamicspread.DynamicSpreadDataLoader;
import com.stano.planner.engine.main.loader.environment.EnvironmentLoader;
import com.stano.planner.engine.main.loader.environmentdata.EnvironmentDataLoaderFactory;
import com.stano.planner.engine.main.loader.forecaststructure.ForecastStructureLoader;
import com.stano.planner.engine.main.loader.jobLaborData.JobLaborDataLoader;
import com.stano.planner.engine.main.loader.kbi.KBIDataLoaderFactory;
import com.stano.planner.engine.main.loader.kbi.KBIEnvFlowPlanLoader;
import com.stano.planner.engine.main.loader.kbi.KBILaborConfigLoader;
import com.stano.planner.engine.main.loader.laborstructure.LaborStructureLoader;
import com.stano.planner.engine.main.loader.plannedshift.PlannedShiftLoader;
import com.stano.planner.engine.main.loader.sharewith.ShareWithLoader;
import com.stano.planner.engine.main.loader.standardset.StandardSetLoader;
import com.stano.planner.engine.main.loader.tempflowpattern.TempFlowPatternLoader;
import com.stano.planner.engine.repositories.PropertyDAO;
import com.stano.planner.engine.repositories.PropertyDataDAO;
import com.stano.planner.util.Progress;
import org.hibernate.SessionFactory;
import org.joda.time.DateTimeConstants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class PlannerModelLoader {

   @Autowired private SessionFactory watsonSessionFactory;
   @Autowired private PropertyDAO propertyDAO;
   @Autowired private LaborStructureLoader laborStructureLoader;
   @Autowired private ForecastStructureLoader forecastStructureLoader;
   @Autowired private KBIDataLoaderFactory kbiDataLoaderFactory;
   @Autowired private JobLaborDataLoader jobLaborDataLoader;
   @Autowired private EnvironmentDataLoaderFactory environmentDataLoaderFactory;
   @Autowired private EnvironmentLoader environmentLoader;
   @Autowired private ActualFlowPatternLoader actualFlowPatternLoader;
   @Autowired private TempFlowPatternLoader tempFlowPatternLoader;
   @Autowired private StandardSetLoader standardSetLoader;
   @Autowired private ShareWithLoader shareWithLoader;
   @Autowired private PlannedShiftLoader plannedShiftLoader;
   @Autowired private DynamicSpreadDataLoader dynamicSpreadDataLoader;
   @Autowired private PropertyDataDAO propertyDataDAO;
   @Autowired private KBIEnvFlowPlanLoader kbiEnvFlowPlanLoader;
   @Autowired private KBILaborConfigLoader kbiLaborConfigLoader;

   public PlannerModel loadInitialReadOnlyValues(GenerateLaborDTO generateLaborDTO, Progress progress) {

      watsonSessionFactory.getCurrentSession().setDefaultReadOnly(true);

      PlannerModel plannerModel = createPlannerModel(generateLaborDTO, progress);

      progress.setMessage("Loading data");

      standardSetLoader.load(generateLaborDTO, plannerModel);

      laborStructureLoader.load(generateLaborDTO, plannerModel);

      forecastStructureLoader.load(generateLaborDTO, plannerModel);

      environmentLoader.load(generateLaborDTO, plannerModel);

      actualFlowPatternLoader.load(plannerModel);

      kbiDataLoaderFactory.getKBIDataLoader(plannerModel).loadKBIData(plannerModel);

      tempFlowPatternLoader.load(plannerModel);

      environmentDataLoaderFactory.getEnvironmentDataLoader(plannerModel).loadEnvironmentData(plannerModel);

      shareWithLoader.load(plannerModel);

      kbiEnvFlowPlanLoader.load(plannerModel);

      kbiLaborConfigLoader.load(plannerModel);

      plannerModel.setDynamicSpreadProvider(dynamicSpreadDataLoader.load(plannerModel));

      watsonSessionFactory.getCurrentSession().setDefaultReadOnly(false);

      plannerModel.setSyncArrivalTime(propertyDataDAO.getValueAsBoolean(plannerModel.getProperty(), PropertyDataKey.syncArrivalTime, false));
      plannerModel.setAuditSystemPlannedShifts(propertyDataDAO.getValueAsBoolean(plannerModel.getProperty(), PropertyDataKey.systemPlannedShiftAudit, false));

      return plannerModel;
   }

   public void loadInitialMutableData(GenerateLaborDTO generateLaborDTO, PlannerModel plannerModel) {

      jobLaborDataLoader.load(plannerModel);
   }

   public void loadData(GenerateLaborDTO generateLaborDTO, PlannerModel plannerModel) {

      plannedShiftLoader.load(plannerModel);
   }

   private PlannerModel createPlannerModel(GenerateLaborDTO generateLaborDTO, Progress progress) {

      PlannerModel plannerModel = new PlannerModel();

      plannerModel.setLogCalculations(generateLaborDTO.isLogCalculations());
      plannerModel.setPlannerMode(generateLaborDTO.getPlannerMode());
      plannerModel.setDates(generateLaborDTO.getDateRange());
      plannerModel.setClearSchedules(generateLaborDTO.isClearSchedules());
      plannerModel.setCalculateKBIs(generateLaborDTO.isCalculateKBIs());
      plannerModel.setProgress(progress);

      Property property = propertyDAO.findById(generateLaborDTO.getPropertyID());
      plannerModel.setProperty(property);
      plannerModel.setAvailableWeightingCalculators(property.getPlannedShiftWeightingCalculators());
      plannerModel.setLegacyFlowPatternRounding(propertyDataDAO.getValueAsBoolean(property, PropertyDataKey.legacyFlowPatternRounding, false));
      plannerModel.setMaxDurationMinutesForDynamicWork(loadMaxShiftForDynamicWork(plannerModel.getProperty()));
      plannerModel.setGeneratorMode(generateLaborDTO.getGeneratorMode());
      plannerModel.setCurrentSystemDate(calculateCurrentSystemDate(plannerModel.getProperty()));
      plannerModel.setFlowAssuptionThreshold(propertyDataDAO.getValueAsInt(plannerModel.getProperty(),
                                                                           PropertyDataKey.flowAssumptionThreshold,
                                                                           (int)PropertyDataKey.flowAssumptionThreshold.getDefaultValue()));
      return plannerModel;
   }

   private int loadMaxShiftForDynamicWork(Property property) {

      return DateTimeConstants.MINUTES_PER_HOUR *
             propertyDataDAO.getValueAsInt(property,
                                           PropertyDataKey.plannerEngineMaxDurationForDynamicWork,
                                           (Integer)PropertyDataKey.plannerEngineMaxDurationForDynamicWork.getDefaultValue());
   }

    private LocalDate calculateCurrentSystemDate(Property property) {
        return propertyDataDAO.getValueAsDate(property, PropertyDataKey.overrideCurrentSystemDate, LocalDate.now());
    }
}
