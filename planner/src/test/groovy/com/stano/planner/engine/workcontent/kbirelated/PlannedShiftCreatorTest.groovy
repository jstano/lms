package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.InheritedPlannerSettings
import com.stano.planner.engine.entities.LaborLevel
import com.stano.planner.engine.entities.PeriodLength
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.ShiftCategory
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime

import static com.stano.planner.engine.entities.PlanType.FORECAST
import static com.stano.planner.engine.entities.PlanType.ORIGINAL
import static com.stano.planner.engine.entities.PlannerMode.PROJECTED

public class PlannedShiftCreatorTest extends Specification {

   def "empty workContentTrackerBean should not generate any planned shifts"() {
      def workContentTrackerBean = Mock(WorkContentTrackerBean)
      def generatorParameters = Mock(GeneratorParameters)
      def plannerModel = Mock(PlannerModel)
      def assignment = Mock(Assignment)

      generatorParameters.getAssignment() >> assignment
      generatorParameters.getPlannerModel() >> plannerModel
      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED

      def plannedShiftCreator = new PlannedShiftCreator()

      when:
      def results = plannedShiftCreator.createPlannedShiftRecords(workContentTrackerBean, generatorParameters, true)

      then:
      results.isEmpty()
   }

   def "planned shifts are created with the default category for the property of that shift"() {
      PlannedShiftCreator plannedShiftCreator = new PlannedShiftCreator()

      given:
      ShiftCategory defaultShiftCategory = new ShiftCategory(id: 2)
      Property property = new Property(id: 2, defaultShiftCategory: defaultShiftCategory)

      GeneratorParameters generatorParameters = Mock(GeneratorParameters) {
         getAssignment() >> new Assignment(id: 5, level: new LaborLevel(job: true), property: property)
      }

      and:
      WorkContentTrackerBean workContentTracker = Mock(WorkContentTrackerBean) {
         getMinValue() >> 1
         getStartDateTime() >> LocalDateTime.of(2014, 10, 10, 10, 0)
         getEndDateTime() >> LocalDateTime.of(2014, 10, 10, 15, 0)
         getShiftStartDateTime() >> ldt(2014, 10, 10, 10, 0)
      }

      when:
      List<PlannedShift> results = plannedShiftCreator.createPlannedShiftRecords(workContentTracker, generatorParameters, true)

      then:
      results[0].shiftCategory == defaultShiftCategory
   }

   def "planned shifts are creat�ed with the DateShiftGeneratedFrom based on the Shift Date in the generator parameters, not the shift start Date Time" () {
      PlannedShiftCreator plannedShiftCreator = new PlannedShiftCreator()

      given: "the generator parameters are setup with the shift date that was being processed, along with the other needed parameters"
      ShiftCategory defaultShiftCategory = new ShiftCategory(id: 2)
      Property property = new Property(id: 2, defaultShiftCategory: defaultShiftCategory)
      LocalDate shiftGenerationDate = ld(2016, 8, 6)
      PlannerModel plannerModel = new PlannerModel(plannerMode: PROJECTED)
      GeneratorParameters generatorParameters = new GeneratorParameters(plannerModel,
                                                                        new Assignment(property: property, level: new LaborLevel(job: true)),
                                                                        new InheritedPlannerSettings(periodLength: PeriodLength.THIRTY.minutesPerPeriod),
                                                                        shiftGenerationDate,
                                                                        new AssignmentShiftDetail(startTime: lt(16, 0)))

      and: "a workContentTrackBean that needs to create a shift for the next day as the shift spanned midnight"
      WorkContentTrackerBean workContentTrackerBean = new WorkContentTrackerBean(generatorParameters)
      workContentTrackerBean.setStartDateTime(ldt(shiftGenerationDate.plusDays(1), 0, 0))
      workContentTrackerBean.setEndDateTime(ldt(shiftGenerationDate.plusDays(1), 6, 0))
      workContentTrackerBean.setMinValue(1)

      when:
      List<PlannedShift> results = plannedShiftCreator.createPlannedShiftRecords(workContentTrackerBean, generatorParameters, false)

      then:
      results.size() == 2
      with(results[0]) {
         assert it.job == generatorParameters.assignment
         assert it.shiftType == FORECAST
         assert it.shiftDate.equals(shiftGenerationDate.plusDays(1))
         assert it.dateShiftGeneratedFrom.equals(shiftGenerationDate)
         assert it.startDateTime.equals(workContentTrackerBean.startDateTime)
         assert it.endDateTime.equals(workContentTrackerBean.endDateTime)
         assert it.duration == 6.0d
         assert it.assignment == null
         assert it.shiftCategory == defaultShiftCategory
      }

      with(results[1]) {
         assert it.job == generatorParameters.assignment
         assert it.shiftType == ORIGINAL
         assert it.shiftDate.equals(shiftGenerationDate.plusDays(1))
         assert it.dateShiftGeneratedFrom.equals(shiftGenerationDate)
         assert it.startDateTime.equals(workContentTrackerBean.startDateTime)
         assert it.endDateTime.equals(workContentTrackerBean.endDateTime)
         assert it.duration == 6.0d
         assert it.assignment == null
         assert it.shiftCategory == defaultShiftCategory
      }
   }
}
