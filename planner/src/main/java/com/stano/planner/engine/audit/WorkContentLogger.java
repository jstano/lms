package com.stano.planner.engine.audit;

import com.stano.planner.engine.entities.DistributionMethod;
import com.stano.planner.engine.entities.NonFlowedDistributionMethod;
import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.RecurringTaskStandard;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.SpreadStandard;
import com.stano.planner.engine.entities.Units;
import com.stano.planner.engine.entities.WorkContentLog;
import com.stano.planner.engine.entities.WorkContentLogDetail;
import com.stano.planner.engine.entities.WorkContentLogDetailArray;
import com.stano.planner.engine.entities.WorkContentLogDetailArrayType;
import com.stano.planner.engine.entities.WorkType;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItemListCreator;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.TimeValuePair;
import org.springframework.stereotype.Component;

import java.util.LinkedList;
import java.util.List;

@Component
public class WorkContentLogger {
   private LinkedList<WorkContentLog> workContentLogList = new LinkedList<WorkContentLog>();

   public List<WorkContentLog> getWorkContentLogList() {
      return workContentLogList;
   }

   public void createNewWorkContentLog(GeneratorParameters generatorParameters) {
      for (PlanType planType : generatorParameters.getPlannerModel().getPlanTypes()) {
         WorkContentLog workContentLog = new WorkContentLog();
         workContentLog.setShiftDate(generatorParameters.getShiftDate());
         workContentLog.setAssignment(generatorParameters.getAssignment());
         workContentLog.setJob(generatorParameters.getAssignment());
         workContentLog.setPlanType(planType);
         workContentLog.setMaxShift(generatorParameters.getPlannerSettings().getMaxShift());
         workContentLog.setMinShift(generatorParameters.getPlannerSettings().getMinShift());
         workContentLog.setAssignmentShift(generatorParameters.getAssignmentShift());

         addWorkContentLog(workContentLog);
      }
   }

   public WorkContentLog getCurrentWorkContentLog() {
      if (workContentLogList.isEmpty()) {
         throw new IllegalStateException("You must create a WorkContentLog record first");
      }

      return workContentLogList.getLast();
   }

   public void addWorkContentLog(WorkContentLog workContentLog) {
      workContentLogList.addLast(workContentLog);
   }

   public void addWorkContentLogDetail(WorkContentLogDetail workContentLogDetail) {
      workContentLogList.getLast().getWorkContentLogDetails().add(workContentLogDetail);
   }

   public WorkContentLogDetail createNewWorkContentLogDetail(ShiftRelatedStandard shiftRelatedStandard) {
      WorkContentLogDetail workContentLogDetail = new WorkContentLogDetail();
      workContentLogDetail.setWorkContentLog(getCurrentWorkContentLog());
      workContentLogDetail.setKbi(shiftRelatedStandard.getKbi());
      workContentLogDetail.setWorkType(shiftRelatedStandard.getWorkType());
      workContentLogDetail.setUnits(shiftRelatedStandard.getUnits());
      workContentLogDetail.setDistributionMethod(shiftRelatedStandard.getDistributionMethod());
      workContentLogDetail.setEarliestWorkStartTime(shiftRelatedStandard.getEarliestWorkStartTime());
      workContentLogDetail.setLatestWorkEndTime(shiftRelatedStandard.getLatestWorkEndTime());
      workContentLogDetail.setIgnoreRetention(shiftRelatedStandard.isIgnoreRetention());

      getCurrentWorkContentLog().getWorkContentLogDetails().add(workContentLogDetail);

      return workContentLogDetail;
   }

   public WorkContentLogDetail createNewNonFlowedWorkContentLogDetail() {

      WorkContentLogDetail workContentLogDetail = new WorkContentLogDetail();
      workContentLogDetail.setWorkContentLog(getCurrentWorkContentLog());
      workContentLogDetail.setDistributionMethod(DistributionMethod.NON_FLOWED);

      getCurrentWorkContentLog().getWorkContentLogDetails().add(workContentLogDetail);

      return workContentLogDetail;
   }

   public WorkContentLogDetail createNewWorkContentLogDetail(SpreadStandard spreadStandard) {

      WorkContentLogDetail workContentLogDetail = new WorkContentLogDetail();
      workContentLogDetail.setWorkContentLog(getCurrentWorkContentLog());
      workContentLogDetail.setKbi(spreadStandard.getKbi());
      workContentLogDetail.setWorkType(WorkType.DAILY);
      workContentLogDetail.setUnits(Units.HOURS);
      workContentLogDetail.setDistributionMethod(DistributionMethod.NON_FLOWED);
      workContentLogDetail.setFormula("spread");
      getCurrentWorkContentLog().getWorkContentLogDetails().add(workContentLogDetail);

      return workContentLogDetail;
   }

   public WorkContentLogDetail createNewWorkContentLogDetail(RecurringTaskStandard recurringTaskStandard) {

      WorkContentLogDetail workContentLogDetail = new WorkContentLogDetail();
      workContentLogDetail.setWorkContentLog(getCurrentWorkContentLog());
      workContentLogDetail.setKbi(recurringTaskStandard.getKbi());
      workContentLogDetail.setWorkType(WorkType.RECURRING_TASK);
      workContentLogDetail.setUnits(Units.HOURS);
      workContentLogDetail.setDistributionMethod(DistributionMethod.NON_FLOWED);
      workContentLogDetail.setNonFlowedDistributionMethod(NonFlowedDistributionMethod.BEGINNING);

      getCurrentWorkContentLog().getWorkContentLogDetails().add(workContentLogDetail);

      return workContentLogDetail;
   }

   public WorkContentLogDetail getCurrentWorkLogDetail() {

      List<WorkContentLogDetail> details = getCurrentWorkContentLog().getWorkContentLogDetails();

      if (!details.isEmpty()) {
         return getCurrentWorkContentLog().getWorkContentLogDetails().get(details.size() - 1);
      }

      return new WorkContentLogDetail();
   }

   public void addDistributionListToCurrentWorkLogDetail(List<DistributionItem> distributionItemList,
                                                         WorkContentLogDetailArrayType workContentLogDetailArrayType) {

      WorkContentLogDetail workContentLogDetail = getCurrentWorkLogDetail();

      DistributionItemListCreator distributionItemListCreator = new DistributionItemListCreator();
      List<TimeValuePair> detailArrayValues = distributionItemListCreator.convert(distributionItemList);

      WorkContentLogDetailArray workContentLogDetailArray = new WorkContentLogDetailArray();
      workContentLogDetailArray.setValues(detailArrayValues);
      workContentLogDetailArray.setWorkContentLogDetailArrayType(workContentLogDetailArrayType);
      workContentLogDetailArray.setWorkContentLogDetail(workContentLogDetail);
      workContentLogDetail.getWorkContentLogDetailArrays().add(workContentLogDetailArray);
   }
}
