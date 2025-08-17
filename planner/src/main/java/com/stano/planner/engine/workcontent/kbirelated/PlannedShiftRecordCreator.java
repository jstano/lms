package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.AssignmentShiftDetail;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.CloneServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PlannedShiftRecordCreator {

   @Autowired private PlannedShiftCreator plannedShiftCreator;

   private CloneServices cloneServices = new CloneServices();

   public List<PlannedShift> createOrMatchExisting(List<DistributionItem> bodiesPerPeriod, GeneratorParameters generatorParameters) {

      return create(bodiesPerPeriod, generatorParameters, true);
   }

   public List<PlannedShift> createDoNotAttemptToMatchExisting(List<DistributionItem> bodiesPerPeriod, GeneratorParameters generatorParameters) {

      return create(bodiesPerPeriod, generatorParameters, false);
   }

   private List<PlannedShift> create(List<DistributionItem> bodiesPerPeriod, GeneratorParameters generatorParameters, boolean checkForMatch) {

      bodiesPerPeriod = cloneServices.deepClone(bodiesPerPeriod);

      if (generatorParameters.getPlannerSettings().getMaxShift() == 0.0) {
         generatorParameters.getPlannerModel().getProgress().setMessage("Max Shift Zero");

         return new ArrayList<>();
      }
      else {
         return createRecords(bodiesPerPeriod, generatorParameters, checkForMatch);
      }
   }

   private List<PlannedShift> createRecords(List<DistributionItem> bodiesPerPeriod, GeneratorParameters generatorParameters, boolean checkForMatch) {

      List<PlannedShift> records = new ArrayList<PlannedShift>();

      while (true) {

         WorkContentTrackerBean workContentTrackerBean = DistributionItemTracker.findFirstNonZeroDistributionItem(bodiesPerPeriod,
                                                                                                                  generatorParameters);
         if (noWorkFound(workContentTrackerBean)) {
            break;
         }

         AssignmentShiftDetail assignmentShiftDetail = generatorParameters.getAssignmentShiftDetail();

         if (generatorParameters.getPlannerSettings().getGenerateLongShifts()) {
            DistributionItemTracker.findPlannedLongShiftEndpoint(workContentTrackerBean,
                                                                 generatorParameters,
                                                                 bodiesPerPeriod);
         }
         else {
            DistributionItemTracker.findPlannedShiftEndpoint(workContentTrackerBean, generatorParameters, bodiesPerPeriod);
         }

         DistributionItemTracker.adjustForMinShift(workContentTrackerBean,
                                                   assignmentShiftDetail.toDateTimeRange(generatorParameters.getShiftDate()).getEndDateTime(),
                                                   generatorParameters);

         DistributionItemTracker.findPlannedShiftMinimumValueInRange(workContentTrackerBean, bodiesPerPeriod);
         DistributionItemTracker.deductMinimumValueFromListItems(bodiesPerPeriod, workContentTrackerBean);

         if (isAtEndOfPeriods(workContentTrackerBean, bodiesPerPeriod)) {
            break;
         }

         records.addAll(plannedShiftCreator.createPlannedShiftRecords(workContentTrackerBean, generatorParameters, checkForMatch));
      }

      return records;
   }

   private boolean isAtEndOfPeriods(WorkContentTrackerBean workContentTrackerBean, List<DistributionItem> bodiesPerPeriod) {

      return workContentTrackerBean.getEndingIndex() >= bodiesPerPeriod.size() - 1;
   }

   private boolean noWorkFound(WorkContentTrackerBean workContentTrackerBean) {

      return workContentTrackerBean == null;
   }
}
