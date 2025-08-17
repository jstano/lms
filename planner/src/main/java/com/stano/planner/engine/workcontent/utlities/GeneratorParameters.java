package com.stano.planner.engine.workcontent.utlities;

import com.unifocus.framework.datetimerange.DateTimeRange;
import com.unifocus.framework.datetimerange.DateTimeRangeWithPeriodLength;
import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.AssignmentShiftDetail;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.main.PlannerModel;
import com.unifocus.framework.datetime.DateTimeConstants;
import java.time.LocalDate;

public class GeneratorParameters {
   private final PlannerModel plannerModel;
   private final Assignment assignment;
   private final PlannerSettings plannerSettings;
   private final LocalDate shiftDate;
   private final AssignmentShiftDetail assignmentShiftDetail;

   public GeneratorParameters(PlannerModel plannerModel,
                              Assignment assignment,
                              PlannerSettings plannerSettings,
                              LocalDate shiftDate,
                              AssignmentShiftDetail assignmentShiftDetail) {

      this.assignment = assignment;
      this.plannerSettings = plannerSettings;
      this.shiftDate = shiftDate;
      this.plannerModel = plannerModel;
      this.assignmentShiftDetail = assignmentShiftDetail;
   }

   public PlannerModel getPlannerModel() {

      return plannerModel;
   }

   public StandardSet getStandardSet() {

      return plannerModel.isDynamicStandardSetsMode() ? plannerModel.getStandardSetForDate(shiftDate) : plannerModel.getStandardSet();
   }

   public Assignment getAssignment() {

      return assignment;
   }

   public PlannerSettings getPlannerSettings() {

      return plannerSettings;
   }

   public LocalDate getShiftDate() {

      return shiftDate;
   }

   public AssignmentShift getAssignmentShift() {

      return assignmentShiftDetail.getAssignmentShift();

   }

   public AssignmentShiftDetail getAssignmentShiftDetail() {

      return assignmentShiftDetail;
   }

   public DateTimeRangeWithPeriodLength getShiftDateRange() {

      DateTimeRange shiftDateTimeRange = assignmentShiftDetail.toDateTimeRange(shiftDate);
      return DateTimeRangeWithPeriodLength.of(shiftDateTimeRange, plannerSettings.getPeriodLength());

   }

   public int getPeriodsPerDay() {

      return (DateTimeConstants.MINUTES_PER_HOUR / plannerSettings.getPeriodLength()) * DateTimeConstants.HOURS_PER_DAY;
   }

   public int getMaxShiftLengthInPeriods() {

      double maxShiftLength = plannerSettings.getMaxShift();
      int periodsPerHour = DateTimeConstants.MINUTES_PER_HOUR / plannerSettings.getPeriodLength();

      return  (int)(maxShiftLength * periodsPerHour);
   }
}
