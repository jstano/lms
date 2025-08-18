package com.stano.planner.engine.main;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.Environments;
import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.entities.FlowPlan;
import com.stano.planner.engine.entities.GeneratorMode;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.KBILaborConfig;
import com.stano.planner.engine.entities.KbiId;
import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.PlannedShiftWeightingCalculator;
import com.stano.planner.engine.entities.PlannedShiftWeightingCalculatorCategory;
import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.entities.RecurringTaskStandard;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.SpreadStandard;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.entities.WorkContentLog;
import com.stano.planner.engine.entities.WorkContentLogArray;
import com.stano.planner.engine.entities.WorkContentLogArrayType;
import com.stano.planner.engine.entities.WorkContentLogDetail;
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType;
import com.stano.planner.engine.main.loader.sharewith.ShareWithScheduleStructure;
import com.stano.planner.engine.main.model.ActualFlowPatterns;
import com.stano.planner.engine.main.model.EnvironmentData;
import com.stano.planner.engine.main.model.ExistingJobLaborData;
import com.stano.planner.engine.main.model.ForecastStructure;
import com.stano.planner.engine.main.model.LaborStructure;
import com.stano.planner.engine.workcontent.kbirelated.KbiRelatedResults;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.stano.planner.engine.workcontent.utlities.DynamicSpreadProvider;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.Progress;
import com.unifocus.framework.daterange.ArbitraryDateRange;
import com.unifocus.framework.daterange.DateRange;
import org.joda.time.DateTimeConstants;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class PlannerModel {
   private PlannerMode plannerMode;
   private DateRange dates;
   private Property property;
   private StandardSet standardSet;
   private boolean clearSchedules;
   private boolean calculateKBIs;
   private boolean logCalculations;
   private Assignment currentAssignment;
   private GeneratorMode generatorMode;

   private Progress progress;

   private LaborStructure laborStructure;
   private ForecastStructure forecastStructure;
   private Environments environments;
   private ActualFlowPatterns actualFlowPatterns;
   private ShareWithScheduleStructure shareWithScheduleStructure = new ShareWithScheduleStructure();

   private EnvironmentData environmentData;
   private Map<KBI, Map<LocalDate, Integer>> kbiMap = new HashMap<KBI, Map<LocalDate, Integer>>();
   private DynamicSpreadProvider dynamicSpreadProvider;

   private KbiRelatedResults kbiRelatedResults = new KbiRelatedResults();

   private Map<Integer, ExistingJobLaborData> existingJobLaborDataByJobId = new HashMap<>();

   private Map<KbiId, Map<LocalDate, FlowPattern>> tempFlowPatternsByKBIId = new HashMap<>();

   private DistributionItemListCreator distributionItemListCreator = new DistributionItemListCreator();

   private boolean auditSystemPlannedShifts;
   private Map<Integer, List<PlannedShift>> scheduledPlannedShifts;
   private Map<Integer, List<PlannedShift>> plannedShiftsWithPendingRequests;

   private List<PlannedShiftWeightingCalculator> availableWorkContentWeightingCalculators = new ArrayList<PlannedShiftWeightingCalculator>();
   private List<PlannedShiftWeightingCalculator> availableShiftAllocatorWeightingCalculators = new ArrayList<PlannedShiftWeightingCalculator>();

   private int maxDurationMinutesForDynamicWork;
   private LocalDate currentSystemDate;
   private int flowAssumptionThreshold;

   private boolean legacyFlowPatternRounding;
   private Map<KbiId, Map<Integer, FlowPlan>> kbiToEnvFlowPlanMap = new HashMap<>();
   private Map<KbiId, KBILaborConfig> kbiToKBILaborConfigMap = new HashMap<>();

   private boolean propertyDataEnabledDynamicStandardSets;
   private boolean dynamicStandardSetsMode;
   private StandardSet standardSetOnHighestDynamicRange;
   private List<StandardSet> dynamicStandardSets = new ArrayList<>();
   private Map<LocalDate, StandardSet> effectiveDynamicStandardSets = new HashMap<>();
   private Map<LocalDate, Integer> dynamicStandardSetsKBIValues = new HashMap<>();

   public PlannerMode getPlannerMode() {
      return plannerMode;
   }

   public void setPlannerMode(PlannerMode plannerMode) {
      this.plannerMode = plannerMode;
   }

   public int getKbiValue(KBI kbi, LocalDate localDate) {
      return kbiMap.get(kbi).get(localDate) != null ? kbiMap.get(kbi).get(localDate) : 0;
   }

   public int getKbiValueForWeek(KBI kbi, LocalDate shiftDate) {
      Property property = kbi.getProperty();
      DateRange currentWeek = property.getCurrentWeek();

      int totalForWeek = 0;

      for (LocalDate date : currentWeek.getDateRangeContainingDate(shiftDate)) {

         totalForWeek += getKbiValue(kbi, date);
      }

      return totalForWeek;
   }

   public LaborStructure getLaborStructure() {
      return laborStructure;
   }

   public void setLaborStructure(LaborStructure laborStructure) {
      this.laborStructure = laborStructure;
   }

   public ForecastStructure getForecastStructure() {
      return forecastStructure;
   }

   public void setForecastStructure(ForecastStructure forecastStructure) {
      this.forecastStructure = forecastStructure;
   }

   public Environments getEnvironments() {
      return environments;
   }

   public void setEnvironments(Environments environments) {
      this.environments = environments;
   }

   public ActualFlowPatterns getActualFlowPatterns() {
      return actualFlowPatterns;
   }

   public void setActualFlowPatterns(ActualFlowPatterns actualFlowPatterns) {
      this.actualFlowPatterns = actualFlowPatterns;
   }

   public EnvironmentData getEnvironmentData() {
      return environmentData;
   }

   public void setEnvironmentData(EnvironmentData environmentData) {
      this.environmentData = environmentData;
   }

   public DateRange getDates() {
      return dates;
   }

   public void setDates(DateRange dates) {
      this.dates = dates;
   }

   public Property getProperty() {
      return property;
   }

   public void setProperty(Property property) {
      this.property = property;
   }

   public StandardSet getStandardSet() {
      return dynamicStandardSetsMode && standardSetOnHighestDynamicRange != null ? standardSetOnHighestDynamicRange : standardSet;
   }

   public void setStandardSet(StandardSet standardSet) {
      this.standardSet = standardSet;
   }

   public boolean isClearSchedules() {
      return clearSchedules;
   }

   public void setClearSchedules(boolean clearSchedules) {
      this.clearSchedules = clearSchedules;
   }

   public boolean isCalculateKBIs() {
      return calculateKBIs;
   }

   public void setCalculateKBIs(boolean calculateKBIs) {
      this.calculateKBIs = calculateKBIs;
   }

   public Progress getProgress() {
      return progress;
   }

   public void setProgress(Progress progress) {
      this.progress = progress;
   }

   public Map<KBI, Map<LocalDate, Integer>> getKbiMap() {
      return kbiMap;
   }

   public void setKbiMap(Map<KBI, Map<LocalDate, Integer>> kbiMap) {
      this.kbiMap = kbiMap;
   }

   public List<KbiId> getKBIIds() {
      return kbiMap.keySet().stream().map(KBI::id).collect(Collectors.toList());
   }

   public DateRange getDatesForKBILoader() {
      return ArbitraryDateRange.of(dates.getStartDate().minusDays(DateTimeConstants.DAYS_PER_WEEK),
                                   dates.getEndDate().plusDays(DateTimeConstants.DAYS_PER_WEEK));
   }

   public DynamicSpreadProvider getDynamicSpreadProvider() {
      return dynamicSpreadProvider;
   }

   public void setDynamicSpreadProvider(DynamicSpreadProvider dynamicSpreadProvider) {
      this.dynamicSpreadProvider = dynamicSpreadProvider;
   }

   public boolean isLogCalculations() {
      return logCalculations;
   }

   public void setLogCalculations(boolean logCalculations) {
      this.logCalculations = logCalculations;
   }

   public PlanType getPrimaryPlanType() {
      return switch (plannerMode) {
         case PROJECTED -> PlanType.FORECAST;
         case RE_PROJECT -> PlanType.ORIGINAL;
         case STANDARD -> PlanType.STANDARD;
         default -> throw new UnsupportedOperationException("This should not be invoked.");
      };
   }

   public List<PlanType> getPlanTypes() {
      return switch (plannerMode) {
         case PROJECTED -> Arrays.asList(PlanType.FORECAST, PlanType.ORIGINAL);
         case PROJECTED_FORECAST_ONLY -> List.of(PlanType.FORECAST);
         case RE_PROJECT -> List.of(PlanType.ORIGINAL);
         case STANDARD -> List.of(PlanType.STANDARD);
      };
   }

   public KbiRelatedResults getKbiRelatedResults() {
      return kbiRelatedResults;
   }

   public void createNewWorkContentLog(GeneratorParameters generatorParameters) {
      kbiRelatedResults.getWorkContentLogger().createNewWorkContentLog(generatorParameters);
   }

   public void setExistingJobLaborDataByJobId(Map<Integer, ExistingJobLaborData> existingJobLaborDataByJobId) {
      this.existingJobLaborDataByJobId = existingJobLaborDataByJobId;
   }

   public Optional<ExistingJobLaborData> getExistingJobLaborData(int jobId) {
      return Optional.ofNullable(existingJobLaborDataByJobId.get(jobId));
   }

   public Optional<FlowPattern> getTempFlowPatternForKBIAndDate(KBI kbi, LocalDate date) {
      if (tempFlowPatternsByKBIId.containsKey(kbi.id())) {
         return Optional.ofNullable(tempFlowPatternsByKBIId.get(kbi.id()).getOrDefault(date, null));
      }

      return Optional.empty();
   }

   public void setTempFlowPatternsByKBIId(Map<KbiId, Map<LocalDate, FlowPattern>> tempFlowPatternsByKBIId) {
      this.tempFlowPatternsByKBIId = tempFlowPatternsByKBIId;
   }

   public void clearJobLaborDataForJobsAndDates() {
      for (Integer jobid : laborStructure.getJobIds()) {
         getExistingJobLaborData(jobid).ifPresent(jld -> jld.clearDataForTypes(getPlanTypes()));
      }
   }

   public WorkContentLog getCurrentWorkContentLog() {
      return getKbiRelatedResults().getWorkContentLogger().getCurrentWorkContentLog();
   }

   public WorkContentLogDetail getCurrentWorkLogDetail() {
      return getKbiRelatedResults().getWorkContentLogger().getCurrentWorkLogDetail();
   }

   public WorkContentLogDetail createNewWorkContentLogDetail(ShiftRelatedStandard shiftRelatedStandard) {
      return getKbiRelatedResults().getWorkContentLogger().createNewWorkContentLogDetail(shiftRelatedStandard);
   }

   public WorkContentLogDetail createNewWorkContentLogDetail(RecurringTaskStandard recurringTaskStandard) {
      return getKbiRelatedResults().getWorkContentLogger().createNewWorkContentLogDetail(recurringTaskStandard);
   }

   public WorkContentLogDetail createNewNonFlowedWorkContentLogDetail() {
      return getKbiRelatedResults().getWorkContentLogger().createNewNonFlowedWorkContentLogDetail();
   }

   public WorkContentLogDetail createNewWorkContentLogDetail(SpreadStandard spreadStandard) {
      return getKbiRelatedResults().getWorkContentLogger().createNewWorkContentLogDetail(spreadStandard);
   }

   public void addDistributionListToCurrentWorkLogDetail(List<DistributionItem> distributionItemList,
                                                         WorkContentLogDetailArrayType workContentLogDetailArrayType) {
      if (logCalculations) {
         getKbiRelatedResults().getWorkContentLogger().addDistributionListToCurrentWorkLogDetail(distributionItemList, workContentLogDetailArrayType);
      }
   }

   public void addWorkContentLogArrayToCurrentWorkLog(WorkContentLogArray workContentLogArray) {
      if (logCalculations) {
         getCurrentWorkContentLog().getWorkContentLogArrays().add(workContentLogArray);
      }
   }

   public void addDistributionItemArrayToCurrentWorkLog(List<DistributionItem> minOrMaxList, WorkContentLogArrayType workContentLogArrayType) {
      if (logCalculations) {
         WorkContentLogArray workContentLogArray = new WorkContentLogArray();
         workContentLogArray.setWorkContentLogArrayType(workContentLogArrayType);
         workContentLogArray.setValues(distributionItemListCreator.convert(minOrMaxList));
         workContentLogArray.setWorkContentLog(getCurrentWorkContentLog());
         addWorkContentLogArrayToCurrentWorkLog(workContentLogArray);
      }
   }

   public ShareWithScheduleStructure getShareWithScheduleStructure() {
      return shareWithScheduleStructure;
   }

   public void setShareWithScheduleStructure(ShareWithScheduleStructure shareWithScheduleStructure) {
      this.shareWithScheduleStructure = shareWithScheduleStructure;
   }

   public boolean isAuditSystemPlannedShifts() {
      return auditSystemPlannedShifts;
   }

   public void setAuditSystemPlannedShifts(boolean auditSystemPlannedShifts) {
      this.auditSystemPlannedShifts = auditSystemPlannedShifts;
   }

   public List<PlannedShift> getScheduledPlannedShiftsForJob(Assignment job) {
      if (scheduledPlannedShifts == null) {
         return new ArrayList<PlannedShift>();
      }

      List<PlannedShift> plannedShifts = scheduledPlannedShifts.get(job.getId());

      if (plannedShifts != null) {
         return plannedShifts;
      }

      return new ArrayList<>();
   }

   public void setScheduledPlannedShifts(Map<Integer, List<PlannedShift>> scheduledPlannedShifts) {
      this.scheduledPlannedShifts = scheduledPlannedShifts;
   }

   public Map<Integer, List<PlannedShift>> getPlannedShiftsWithPendingRequests() {
      return plannedShiftsWithPendingRequests;
   }

   public List<PlannedShift> getPlannedShiftsWithPendingRequestsForJob(Assignment job) {
      if (plannedShiftsWithPendingRequests == null) {
         return new ArrayList<>();
      }

      List<PlannedShift> plannedShifts = plannedShiftsWithPendingRequests.get(job.getId());

      if (plannedShifts != null) {
         return plannedShifts;
      }

      return new ArrayList<>();
   }

   public void setPlannedShiftsWithPendingRequests(Map<Integer, List<PlannedShift>> plannedShiftsWithPendingRequests) {
      this.plannedShiftsWithPendingRequests = plannedShiftsWithPendingRequests;
   }

   public List<PlannedShift> getExistingPlannedShiftsForJob(Assignment job, PlanType planType) {
      return new ArrayList<>();
   }

   public void setAvailableWeightingCalculators(List<PlannedShiftWeightingCalculator> availableWeightingCalculators) {
      availableShiftAllocatorWeightingCalculators.clear();
      availableWorkContentWeightingCalculators.clear();

      for (PlannedShiftWeightingCalculator availableWeightingCalculator : availableWeightingCalculators) {
         if (availableWeightingCalculator.getCalculatorType()
                                         .getPlannedShiftWeightingCalculatorCategory() == PlannedShiftWeightingCalculatorCategory.SHIFT_ALLOCATOR) {
            availableShiftAllocatorWeightingCalculators.add(availableWeightingCalculator);
         }
         if (availableWeightingCalculator.getCalculatorType()
                                         .getPlannedShiftWeightingCalculatorCategory() == PlannedShiftWeightingCalculatorCategory.WORK_CONTENT) {
            availableWorkContentWeightingCalculators.add(availableWeightingCalculator);
         }
      }
   }

   public List<PlannedShiftWeightingCalculator> getAvailableWorkContentWeightingCalculators() {
      return availableWorkContentWeightingCalculators;
   }

   public List<PlannedShiftWeightingCalculator> getAvailableShiftAllocatorWeightingCalculators() {
      return availableShiftAllocatorWeightingCalculators;
   }

   public Assignment getCurrentAssignment() {
      return currentAssignment;
   }

   public void setCurrentAssignment(Assignment currentAssignment) {
      this.currentAssignment = currentAssignment;
   }

   public GeneratorMode getGeneratorMode() {
      return generatorMode;
   }

   public void setGeneratorMode(GeneratorMode generatorMode) {
      this.generatorMode = generatorMode;
   }

   public int getMaxDurationMinutesForDynamicWork() {
      return maxDurationMinutesForDynamicWork;
   }

   public void setMaxDurationMinutesForDynamicWork(int maxDurationMinutesForDynamicWork) {
      this.maxDurationMinutesForDynamicWork = maxDurationMinutesForDynamicWork;
   }

   public LocalDate getCurrentSystemDate() {
      return currentSystemDate;
   }

   public void setCurrentSystemDate(LocalDate currentSystemDate) {
      this.currentSystemDate = currentSystemDate;
   }

   public int getFlowAssumptionThreshold() {
      return flowAssumptionThreshold;
   }

   public void setFlowAssumptionThreshold(int flowAssumptionThreshold) {
      this.flowAssumptionThreshold = flowAssumptionThreshold;
   }

   public boolean isLegacyFlowPatternRounding() {
      return legacyFlowPatternRounding;
   }

   public void setLegacyFlowPatternRounding(boolean legacyFlowPatternRounding) {
      this.legacyFlowPatternRounding = legacyFlowPatternRounding;
   }

   public Optional<FlowPlan> getEnvFlowPlanForKBIAndEnvironment(KbiId kbiId, int environmentId) {
      if (kbiToEnvFlowPlanMap.containsKey(kbiId)) {
         return Optional.ofNullable(kbiToEnvFlowPlanMap.get(kbiId).get(environmentId));
      }
      return Optional.empty();
   }

   public void setKBIToEnvFlowPlanMap(Map<KbiId, Map<Integer, FlowPlan>> kbiToEnvFlowPlanMap) {
      this.kbiToEnvFlowPlanMap = kbiToEnvFlowPlanMap;
   }

   public Optional<KBILaborConfig> getKBILaborConfigForKBI(KbiId kbiId) {
      return Optional.ofNullable(kbiToKBILaborConfigMap.get(kbiId));
   }

   public void setKBIToKBILaborConfigMap(Map<KbiId, KBILaborConfig> kbiToKBILaborConfigMap) {
      this.kbiToKBILaborConfigMap = kbiToKBILaborConfigMap;
   }

   public boolean isPropertyDataEnabledDynamicStandardSets() {
      return propertyDataEnabledDynamicStandardSets;
   }

   public void setPropertyDataEnabledDynamicStandardSets(boolean propertyDataEnabledDynamicStandardSets) {
      this.propertyDataEnabledDynamicStandardSets = propertyDataEnabledDynamicStandardSets;
   }

   public boolean isDynamicStandardSetsMode() {
      return dynamicStandardSetsMode;
   }

   public void setDynamicStandardSetsMode(boolean dynamicStandardSetsMode) {
      this.dynamicStandardSetsMode = dynamicStandardSetsMode;
   }

   public Map<LocalDate, StandardSet> getEffectiveDynamicStandardSets() {
      return effectiveDynamicStandardSets;
   }

   public void setStandardSetOnHighestDynamicRange(StandardSet standardSetOnHighestDynamicRange) {
      this.standardSetOnHighestDynamicRange = standardSetOnHighestDynamicRange;
   }

   public List<StandardSet> getDynamicStandardSets() {
      return dynamicStandardSets;
   }

   public void setDynamicStandardSets(List<StandardSet> dynamicStandardSets) {
      this.dynamicStandardSets = dynamicStandardSets;
   }

   public void setEffectiveDynamicStandardSets(Map<LocalDate, StandardSet> effectiveDynamicStandardSets) {

      this.effectiveDynamicStandardSets = effectiveDynamicStandardSets;
   }

   public StandardSet getStandardSetForDate(LocalDate date) {
      return effectiveDynamicStandardSets.getOrDefault(date, getStandardSet());
   }

   public int getDynamicStandardSetsKBIValueForDate(LocalDate date) {
      return dynamicStandardSetsKBIValues.getOrDefault(date, 0);
   }

   public void setDynamicStandardSetsKBIValues(Map<LocalDate, Integer> dynamicStandardSetsKBIValues) {
      this.dynamicStandardSetsKBIValues = dynamicStandardSetsKBIValues;
   }

   public void clearStandardSetUtilizedLogs() {
   }
}
