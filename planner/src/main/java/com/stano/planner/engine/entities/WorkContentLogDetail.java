package com.stano.planner.engine.entities;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class WorkContentLogDetail {
   private int id;
   private WorkContentLog workContentLog;
   private KBI kbi;
   private Integer kbiValue;
   private Integer suppressValue;
   private WorkType workType;
   private Units units;
   private Integer fromVolume;
   private Integer toVolume;
   private Double standardValue;
   private Double workInMinutes;
   private String formula;
   private DistributionMethod distributionMethod;
   private NonFlowedDistributionMethod nonFlowedDistributionMethod;
   private FlowPattern flowPattern;
   private Boolean flowPatternActualDataUsed;
   private Integer flowPatternIdUsedForActualData;
   private Boolean ignoreRetention;
   private LocalTime earliestWorkStartTime;
   private LocalTime latestWorkEndTime;
   private List<WorkContentLogDetailArray> workContentLogDetailArrays = new ArrayList<WorkContentLogDetailArray>();

   public int getId() {
      return id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public WorkContentLog getWorkContentLog() {
      return workContentLog;
   }

   public void setWorkContentLog(WorkContentLog workContentLog) {
      this.workContentLog = workContentLog;
   }

   public KBI getKbi() {
      return kbi;
   }

   public void setKbi(KBI kbi) {
      this.kbi = kbi;
   }

   public Integer getKbiValue() {
      return kbiValue;
   }

   public void setKbiValue(Integer kbiValue) {
      this.kbiValue = kbiValue;
   }

   public Integer getSuppressValue() {
      return suppressValue;
   }

   public void setSuppressValue(Integer suppressValue) {
      this.suppressValue = suppressValue;
   }

   public WorkType getWorkType() {
      return workType;
   }

   public void setWorkType(WorkType workType) {
      this.workType = workType;
   }

   public Units getUnits() {
      return units;
   }

   public void setUnits(Units units) {
      this.units = units;
   }

   public Integer getFromVolume() {
      return fromVolume;
   }

   public void setFromVolume(Integer fromVolume) {
      this.fromVolume = fromVolume;
   }

   public Integer getToVolume() {
      return toVolume;
   }

   public void setToVolume(Integer toVolume) {
      this.toVolume = toVolume;
   }

   public Double getStandardValue() {
      return standardValue;
   }

   public void setStandardValue(Double standardValue) {
      this.standardValue = standardValue;
   }

   public Double getWorkInMinutes() {
      return workInMinutes;
   }

   public void setWorkInMinutes(Double workInMinutes) {
      this.workInMinutes = workInMinutes;
   }

   public String getFormula() {
      return formula;
   }

   public void setFormula(String formula) {
      this.formula = formula;
   }

   public DistributionMethod getDistributionMethod() {
      return distributionMethod;
   }

   public void setDistributionMethod(DistributionMethod distributionMethod) {
      this.distributionMethod = distributionMethod;
   }

   public NonFlowedDistributionMethod getNonFlowedDistributionMethod() {
      return nonFlowedDistributionMethod;
   }

   public void setNonFlowedDistributionMethod(NonFlowedDistributionMethod nonFlowedDistributionMethod) {
      this.nonFlowedDistributionMethod = nonFlowedDistributionMethod;
   }

   public FlowPattern getFlowPattern() {
      return flowPattern;
   }

   public void setFlowPattern(FlowPattern flowPattern) {
      this.flowPattern = flowPattern;
   }

   public Boolean getFlowPatternActualDataUsed() {
      return flowPatternActualDataUsed;
   }

   public void setFlowPatternActualDataUsed(Boolean flowPatternActualDataUsed) {
      this.flowPatternActualDataUsed = flowPatternActualDataUsed;
   }

   public Integer getFlowPatternIdUsedForActualData() {
      return flowPatternIdUsedForActualData;
   }

   public void setFlowPatternIdUsedForActualData(Integer flowPatternIdUsedForActualData) {
      this.flowPatternIdUsedForActualData = flowPatternIdUsedForActualData;
   }

   public Boolean getIgnoreRetention() {
      return ignoreRetention;
   }

   public void setIgnoreRetention(Boolean ignoreRetention) {
      this.ignoreRetention = ignoreRetention;
   }

   public LocalTime getEarliestWorkStartTime() {
      return earliestWorkStartTime;
   }

   public void setEarliestWorkStartTime(LocalTime earliestWorkStartTime) {
      this.earliestWorkStartTime = earliestWorkStartTime;
   }

   public LocalTime getLatestWorkEndTime() {
      return latestWorkEndTime;
   }

   public void setLatestWorkEndTime(LocalTime latestWorkEndTime) {
      this.latestWorkEndTime = latestWorkEndTime;
   }

   public List<WorkContentLogDetailArray> getWorkContentLogDetailArrays() {
      return workContentLogDetailArrays;
   }

   public void setWorkContentLogDetailArrays(List<WorkContentLogDetailArray> workContentLogDetailArrays) {
      this.workContentLogDetailArrays = workContentLogDetailArrays;
   }
}
