package com.stano.planner.engine.workcontent.kbirelated;

import com.unifocus.framework.datetimerange.DateTimeRange;
import com.stano.planner.engine.entities.WorkContent;
import com.stano.planner.engine.workcontent.kbirelated.distributors.DistributionItem;
import com.stano.planner.engine.workcontent.simplenonflowed.WorkContentCreatorUtility;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.CloneServices;
import com.stano.planner.util.DurationUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class WorkContentRecordCreator {

   private CloneServices cloneServices = new CloneServices();

   /**
    * The rules to allocating the proper number of WorkContent records are:
    * <ol>
    * <li>Find the first instance of a value greater than 0.  Use the datetime as the start-time</li>
    * <li>iterate the list until a null or value greater than the previous</li>
    * <li>if current value is null, the previous record datetime is the end-time for a record.  This makes one WorkContent record.</li>
    * <li></li>
    * </ol>
    */
   public List<WorkContent> create(List<DistributionItem> bodiesPerPeriod, GeneratorParameters generatorParameters) {

      bodiesPerPeriod = cloneServices.deepClone(bodiesPerPeriod);

      List<WorkContent> records = new ArrayList<WorkContent>();

      while (true) {

         WorkContentTrackerBean workContentTrackerBean = DistributionItemTracker.findFirstNonZeroDistributionItem(bodiesPerPeriod,
                                                                                                                  generatorParameters);
         if (noWorkFound(workContentTrackerBean)) {
            break;
         }

         DistributionItemTracker.findWorkContentEndpoint(workContentTrackerBean, bodiesPerPeriod, generatorParameters);
         DistributionItemTracker.findMinimumValueInRange(workContentTrackerBean, bodiesPerPeriod);
         DistributionItemTracker.deductMinimumValueFromListItems(bodiesPerPeriod, workContentTrackerBean);

         records.addAll(createWorkContentRecords(workContentTrackerBean, generatorParameters));
      }

      return records;
   }

   private boolean noWorkFound(WorkContentTrackerBean workContentTrackerBean) {

      return workContentTrackerBean == null;
   }

   public List<WorkContent> createWorkContentRecords(WorkContentTrackerBean workContentTrackerBean, GeneratorParameters generatorParameters) {

      List<WorkContent> workContentList = new ArrayList<WorkContent>();

      for (int counter = 0; counter < workContentTrackerBean.getMinValue(); counter++) {
         DateTimeRange workRange = DateTimeRange.of(workContentTrackerBean.getStartDateTime(), workContentTrackerBean.getEndDateTime());

         workContentList.addAll(WorkContentCreatorUtility.createWorkContentRecord(generatorParameters.getPlannerModel().getPlanTypes(),
                                                                                  generatorParameters.getAssignment(),
                                                                                  workContentTrackerBean.getStartDateTime().toLocalDate(),
                                                                                  workContentTrackerBean.getStartDateTime(),
                                                                                  workContentTrackerBean.getStartDateTime(),
                                                                                  workContentTrackerBean.getEndDateTime(),
                                                                                  workContentTrackerBean.getStartDateTime(),
                                                                                  workContentTrackerBean.getEndDateTime(),
                                                                                  DurationUtils.getFractionalHours(workRange.getDuration())));
      }

      return workContentList;
   }
}
