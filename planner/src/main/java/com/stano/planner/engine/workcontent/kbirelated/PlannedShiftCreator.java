package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.PlanType;
import com.stano.planner.engine.entities.PlannedShift;
import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.entities.ShiftSource;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.DurationUtils;
import com.unifocus.framework.datetimerange.DateTimeRange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PlannedShiftCreator {

   @Autowired
   private ExistingPlannedShiftMatcher existingPlannedShiftMatcher;

   public List<PlannedShift> createPlannedShiftRecords(WorkContentTrackerBean workContentTrackerBean,
                                                       GeneratorParameters generatorParameters,
                                                       boolean checkForMatch) {
      Assignment assignment = generatorParameters.getAssignment();
      PlannerMode plannerMode = generatorParameters.getPlannerModel().getPlannerMode();

      List<PlannedShift> plannedShiftList = new ArrayList<PlannedShift>();

      for (int counter = 0; counter < workContentTrackerBean.getMinValue(); counter++) {
         DateTimeRange workRange = DateTimeRange.of(workContentTrackerBean.getStartDateTime(), workContentTrackerBean.getEndDateTime());

         if (plannerMode == PlannerMode.PROJECTED) {
            PlannedShift newPlannedShift = createNewPlannedShift(workContentTrackerBean, assignment, PlanType.FORECAST, workRange);

            if (!checkForMatch) {
               plannedShiftList.add(newPlannedShift);
            }
            else {

               PlannedShift matchingPlannedShift = existingPlannedShiftMatcher.findMatchingPlannedShift(generatorParameters.getPlannerModel(),
                                                                                                        newPlannedShift);
               if (matchingPlannedShift == null) {
                  plannedShiftList.add(newPlannedShift);
               }
            }
         }
         if (plannerMode == PlannerMode.PROJECTED || plannerMode == PlannerMode.RE_PROJECT) {
            plannedShiftList.add(createNewPlannedShift(workContentTrackerBean, assignment, PlanType.ORIGINAL, workRange));
         }
         if (plannerMode == PlannerMode.STANDARD) {
            plannedShiftList.add(createNewPlannedShift(workContentTrackerBean, assignment, PlanType.STANDARD, workRange));
         }
      }
      return plannedShiftList;
   }

   private PlannedShift createNewPlannedShift(WorkContentTrackerBean workContentTrackerBean,
                                              Assignment assignment,
                                              PlanType planType,
                                              DateTimeRange workRange) {

      PlannedShift plannedShift = new PlannedShift();

      plannedShift.setJob(assignment.getJob());
      plannedShift.setAssignment(assignment.isAssignment() ? assignment : null);
      plannedShift.setShiftDate(workContentTrackerBean.getStartDateTime().toLocalDate());
      plannedShift.setDateShiftGeneratedFrom(workContentTrackerBean.getShiftStartDateTime().toLocalDate());
      plannedShift.setShiftType(planType);
      plannedShift.setSource(ShiftSource.AUTO);
      plannedShift.setStartDateTime(workContentTrackerBean.getStartDateTime());
      plannedShift.setEndDateTime(workContentTrackerBean.getEndDateTime());
      plannedShift.setDuration(DurationUtils.getFractionalHours(workRange.getDuration()));
      plannedShift.setShiftCategory(plannedShift.getProperty().getDefaultShiftCategory());

      return plannedShift;
   }
}
