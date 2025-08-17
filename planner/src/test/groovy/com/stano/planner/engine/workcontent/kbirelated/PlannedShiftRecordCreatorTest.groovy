package com.stano.planner.engine.workcontent.kbirelated

import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.AssignmentShift
import com.stano.planner.engine.entities.AssignmentShiftDetail
import com.stano.planner.engine.entities.Environment
import com.stano.planner.engine.entities.Environments
import com.stano.planner.engine.entities.LaborLevel
import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.PlannerSettings
import com.stano.planner.engine.entities.Property
import com.stano.planner.engine.entities.ShiftCategory
import com.stano.planner.engine.entities.StandardSet
import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.workcontent.utlities.ArrayHelper
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters
import com.stano.planner.util.Progress
import com.unifocus.framework.datetimerange.DateTimeRange
import spock.lang.Specification

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

import static com.stano.planner.testutils.DateTimeTestUtils.ldt

public class PlannedShiftRecordCreatorTest extends Specification {

   def arrayHelper
   def plannedShiftRecordCreator
   def plannerSettings
   def assignment
   def standardSet
   def plannerModel
   def assignmentShift
   def environment
   def environments
   def plannedShiftCreator

   def setup() {
      arrayHelper = new ArrayHelper()
      plannedShiftCreator = new PlannedShiftCreator()
      plannedShiftCreator.existingPlannedShiftMatcher = new ExistingPlannedShiftMatcher()
      plannedShiftRecordCreator = new PlannedShiftRecordCreator()
      plannedShiftRecordCreator.plannedShiftCreator = plannedShiftCreator
      plannerSettings = Mock(PlannerSettings)
      assignment = new Assignment(id: 101, property: new Property(defaultShiftCategory: new ShiftCategory()), level: new LaborLevel(job: true))
      standardSet = Mock(StandardSet)
      plannerModel = Mock(PlannerModel)
      plannerModel.getStandardSet() >> standardSet

      assignmentShift = Mock(AssignmentShift)
      environment = Mock(Environment)
      environments = Mock(Environments)
      plannerModel.getEnvironments() >> environments
   }

   def "maxShift == 0 should return an empty list"() {
      def periodLength = 30
      def startTime = LocalDateTime.of(2013, 8, 26, 8, 0)
      def endTime = LocalDateTime.of(2013, 8, 26, 16, 0)
      def shiftDate = startTime.toLocalDate()

      plannerSettings.getPeriodLength() >> periodLength
      plannerSettings.getGenerateLongShifts() >> false
      plannerSettings.getMinShift() >> 0.0
      plannerSettings.getMaxShift() >> 0.0
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD

      plannerModel.getProgress() >> Mock(Progress)
      plannerModel.getScheduledPlannedShiftsForJob(_) >> []

      def generatorParameters = Mock(GeneratorParameters)
      generatorParameters.getShiftDate() >> shiftDate
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getPlannerSettings() >> plannerSettings

      def dateTimeRange = DateTimeRange.of(startTime, endTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)

      when:
      def plannedShifts = plannedShiftRecordCreator.createOrMatchExisting(bodyCountList, generatorParameters)

      then:
      plannedShifts.isEmpty()
   }

   def "test shift ends at 4 pm without long shift logic"() {
      def periodLength = 30
      def startTime = LocalDateTime.of(2013, 8, 26, 8, 0)
      def endTime = LocalDateTime.of(2013, 8, 26, 16, 0)
      def shiftDate = startTime.toLocalDate()
      environments.getEnvironmentForDate(shiftDate)

      def shiftStartTime = startTime.toLocalTime()
      def shiftEndTime = endTime.toLocalTime()
      plannerSettings.getPeriodLength() >> periodLength
      def assignmentShiftDetail = new AssignmentShiftDetail(startTime: shiftStartTime, endTime: shiftEndTime)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)

      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getAssignmentShift() >> assignmentShift
      plannerModel.getScheduledPlannedShiftsForJob(_) >> []
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD

      def dateTimeRange = DateTimeRange.of(startTime, endTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(getExample1Array(), 16, bodyCountList)

      generatorParameters.getShiftDate() >> shiftDate


      plannerSettings.getGenerateLongShifts() >> false
      plannerSettings.getMinShift() >> 4
      plannerSettings.getMaxShift() >> 8

      when:
      def plannedShifts = plannedShiftRecordCreator.createOrMatchExisting(bodyCountList, generatorParameters)

      then:
      plannedShifts.size() == 5
      plannedShifts.get(0).duration == 8.0
      plannedShifts.get(0).shiftDate == startTime.toLocalDate()
      plannedShifts.get(0).startDateTime == startTime
      plannedShifts.get(0).endDateTime == endTime

      plannedShifts.get(1).duration == 4.0
      plannedShifts.get(1).shiftDate == startTime.toLocalDate()
      plannedShifts.get(1).startDateTime.toLocalTime() == LocalTime.of(9, 0)
      plannedShifts.get(1).endDateTime.toLocalTime() == LocalTime.of(13, 0)

      plannedShifts.get(2).duration == 4.0
      plannedShifts.get(2).shiftDate == startTime.toLocalDate()
      plannedShifts.get(2).startDateTime.toLocalTime() == LocalTime.of(10, 0)
      plannedShifts.get(2).endDateTime.toLocalTime() == LocalTime.of(14, 0)

      plannedShifts.get(3).duration == 4.0
      plannedShifts.get(3).shiftDate == startTime.toLocalDate()
      plannedShifts.get(3).startDateTime.toLocalTime() == LocalTime.of(10, 0)
      plannedShifts.get(3).endDateTime.toLocalTime() == LocalTime.of(14, 0)

      plannedShifts.get(4).duration == 4.0
      plannedShifts.get(4).shiftDate == startTime.toLocalDate()
      plannedShifts.get(4).startDateTime.toLocalTime() == LocalTime.of(12, 0)
      plannedShifts.get(4).endDateTime.toLocalTime() == LocalTime.of(16, 0)
   }

   def "test shift ends at 4 pm and generates long shifts"() {
      def periodLength = 30
      def startTime = LocalDateTime.of(2013, 8, 26, 8, 0)
      def endTime = LocalDateTime.of(2013, 8, 26, 16, 0)
      def shiftStartTime = startTime.toLocalTime()
      def shiftEndTime = endTime.toLocalTime()
      def assignmentShiftDetail = new AssignmentShiftDetail(startTime: shiftStartTime, endTime: shiftEndTime)
      plannerSettings.getPeriodLength() >> periodLength

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getAssignmentShift() >> assignmentShift
      plannerModel.getScheduledPlannedShiftsForJob(_) >> []
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD

      def dateTimeRange = new DateTimeRange(startTime, endTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(getExample2Array(), 16, bodyCountList)

      def shiftDate = startTime.toLocalDate()
      generatorParameters.getShiftDate() >> shiftDate

      plannerSettings.getGenerateLongShifts() >> true
      plannerSettings.getMaxShift() >> 8
      plannerSettings.getMinShift() >> 4

      when:
      def plannedShifts = plannedShiftRecordCreator.createOrMatchExisting(bodyCountList, generatorParameters)

      then:
      plannedShifts.size() == 4
      plannedShifts.get(0).duration == 8.0
      plannedShifts.get(0).shiftDate == startTime.toLocalDate()
      plannedShifts.get(0).startDateTime == startTime
      plannedShifts.get(0).endDateTime == endTime

      plannedShifts.get(1).duration == 5.5
      plannedShifts.get(1).shiftDate == startTime.toLocalDate()
      plannedShifts.get(1).startDateTime.toLocalTime() == LocalTime.of(9, 0)
      plannedShifts.get(1).endDateTime.toLocalTime() == LocalTime.of(14, 30)


      plannedShifts.get(2).duration == 4.0
      plannedShifts.get(2).shiftDate == startTime.toLocalDate()
      plannedShifts.get(2).startDateTime.toLocalTime() == LocalTime.of(10, 0)
      plannedShifts.get(2).endDateTime.toLocalTime() == LocalTime.of(14, 0)

      plannedShifts.get(3).duration == 4.0
      plannedShifts.get(3).shiftDate == startTime.toLocalDate()
      plannedShifts.get(3).startDateTime.toLocalTime() == LocalTime.of(10, 0)
      plannedShifts.get(3).endDateTime.toLocalTime() == LocalTime.of(14, 0)
   }

   def "test shift ends at 8 pm and generates long shifts"() {
      def periodLength = 30
      def startTime = LocalDateTime.of(2013, 8, 26, 8, 0)
      def endTime = LocalDateTime.of(2013, 8, 26, 20, 0)
      def shiftDate = startTime.toLocalDate()
      def shiftStartTime = startTime.toLocalTime()
      def shiftEndTime = endTime.toLocalTime()
      def assignmentShiftDetail = new AssignmentShiftDetail(startTime: shiftStartTime, endTime: shiftEndTime)
      plannerSettings.getPeriodLength() >> periodLength

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)
      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getAssignmentShift() >> assignmentShift
      plannerModel.getScheduledPlannedShiftsForJob(_) >> []
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD

      def dateTimeRange = new DateTimeRange(startTime, endTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(getExample3Array(), 16, bodyCountList)

      generatorParameters.getShiftDate() >> shiftDate
      plannerSettings.getGenerateLongShifts() >> true
      plannerSettings.getMaxShift() >> 8
      plannerSettings.getMinShift() >> 4

      when:
      def plannedShifts = plannedShiftRecordCreator.createOrMatchExisting(bodyCountList, generatorParameters)

      then:
      plannedShifts.size() == 6
      plannedShifts.get(0).duration == 8.0
      plannedShifts.get(0).shiftDate == startTime.toLocalDate()
      plannedShifts.get(0).startDateTime == startTime
      plannedShifts.get(0).endDateTime.toLocalTime() == LocalTime.of(16, 0)

      plannedShifts.get(1).duration == 8.0
      plannedShifts.get(1).shiftDate == startTime.toLocalDate()
      plannedShifts.get(1).startDateTime.toLocalTime() == LocalTime.of(9, 0)
      plannedShifts.get(1).endDateTime.toLocalTime() == LocalTime.of(17, 0)

      plannedShifts.get(2).duration == 8.0
      plannedShifts.get(2).shiftDate == startTime.toLocalDate()
      plannedShifts.get(2).startDateTime.toLocalTime() == LocalTime.of(10, 0)
      plannedShifts.get(2).endDateTime.toLocalTime() == LocalTime.of(18, 0)

      plannedShifts.get(3).duration == 4.0
      plannedShifts.get(3).shiftDate == startTime.toLocalDate()
      plannedShifts.get(3).startDateTime.toLocalTime() == LocalTime.of(10, 0)
      plannedShifts.get(3).endDateTime.toLocalTime() == LocalTime.of(14, 0)

      plannedShifts.get(4).duration == 4.0
      plannedShifts.get(4).shiftDate == startTime.toLocalDate()
      plannedShifts.get(4).startDateTime.toLocalTime() == LocalTime.of(16, 0)
      plannedShifts.get(4).endDateTime.toLocalTime() == LocalTime.of(20, 0)

      plannedShifts.get(5).duration == 4.0
      plannedShifts.get(5).shiftDate == startTime.toLocalDate()
      plannedShifts.get(5).startDateTime.toLocalTime() == LocalTime.of(16, 0)
      plannedShifts.get(5).endDateTime.toLocalTime() == LocalTime.of(20, 0)
   }

   def "test matching shift processing works for scheduled shift"() {
      def periodLength = 30
      def startTime = LocalDateTime.of(2013, 8, 26, 8, 0)
      def endTime = LocalDateTime.of(2013, 8, 26, 16, 0)
      def shiftDate = startTime.toLocalDate()
      environments.getEnvironmentForDate(shiftDate)

      def shiftStartTime = startTime.toLocalTime()
      def shiftEndTime = endTime.toLocalTime()
      plannerSettings.getPeriodLength() >> periodLength
      def assignmentShiftDetail = new AssignmentShiftDetail(startTime: shiftStartTime, endTime: shiftEndTime)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)

      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getAssignmentShift() >> assignmentShift

      def dateTimeRange = DateTimeRange.of(startTime, endTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(getExample4Array(), 16, bodyCountList)

      generatorParameters.getShiftDate() >> shiftDate

      plannerSettings.getGenerateLongShifts() >> false
      plannerSettings.getMinShift() >> 4
      plannerSettings.getMaxShift() >> 8

      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED

      def existingScheduledShift = new PlannedShift(job: assignment, startDateTime: ldt(2013, 8, 26, 8, 0), endDateTime: ldt(2013, 8, 26, 16, 0),
                                                    shiftType: PlanType.FORECAST)

      plannerModel.getScheduledPlannedShiftsForJob(assignment) >> [existingScheduledShift]
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(assignment) >> []
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD

      when:
      def plannedShifts = plannedShiftRecordCreator.createOrMatchExisting(bodyCountList, generatorParameters)

      then: "Only one planned shift is returned, for the Type = Original"
      plannedShifts.size() == 1
      plannedShifts[0].shiftType == PlanType.ORIGINAL
   }

   def "test matching shift processing works for shift with pending request"() {
      def periodLength = 30
      def startTime = LocalDateTime.of(2013, 8, 26, 8, 0)
      def endTime = LocalDateTime.of(2013, 8, 26, 16, 0)
      def shiftDate = startTime.toLocalDate()
      environments.getEnvironmentForDate(shiftDate)

      def shiftStartTime = startTime.toLocalTime()
      def shiftEndTime = endTime.toLocalTime()
      plannerSettings.getPeriodLength() >> periodLength
      def assignmentShiftDetail = new AssignmentShiftDetail(startTime: shiftStartTime, endTime: shiftEndTime)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)

      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getAssignmentShift() >> assignmentShift

      def dateTimeRange = DateTimeRange.of(startTime, endTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(getExample4Array(), 16, bodyCountList)

      generatorParameters.getShiftDate() >> shiftDate

      plannerSettings.getGenerateLongShifts() >> false
      plannerSettings.getMinShift() >> 4
      plannerSettings.getMaxShift() >> 8

      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED

      def existingShiftWithPendingRequest = new PlannedShift(job: assignment, startDateTime: ldt(2013, 8, 26, 8, 0), endDateTime: ldt(2013, 8, 26, 16, 0),
                                                             shiftType: PlanType.FORECAST)

      plannerModel.getScheduledPlannedShiftsForJob(assignment) >> []
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(assignment) >> [existingShiftWithPendingRequest]
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD

      when:
      def plannedShifts = plannedShiftRecordCreator.createOrMatchExisting(bodyCountList, generatorParameters)

      then: "Only one planned shift is returned, for the Type = Original"
      plannedShifts.size() == 1
      plannedShifts[0].shiftType == PlanType.ORIGINAL
   }

   def "test the method that does not try to match existing shift processing works"() {
      def periodLength = 30
      def startTime = LocalDateTime.of(2013, 8, 26, 8, 0)
      def endTime = LocalDateTime.of(2013, 8, 26, 16, 0)
      def shiftDate = startTime.toLocalDate()
      environments.getEnvironmentForDate(shiftDate)

      def shiftStartTime = startTime.toLocalTime()
      def shiftEndTime = endTime.toLocalTime()
      plannerSettings.getPeriodLength() >> periodLength
      def assignmentShiftDetail = new AssignmentShiftDetail(startTime: shiftStartTime, endTime: shiftEndTime)

      def generatorParameters = new GeneratorParameters(plannerModel, assignment, plannerSettings, LocalDate.of(2013, 8, 26), assignmentShiftDetail)

      generatorParameters.getPlannerModel() >> plannerModel
      generatorParameters.getAssignmentShift() >> assignmentShift

      def dateTimeRange = DateTimeRange.of(startTime, endTime)
      def bodyCountList = arrayHelper.createDistributionItemArray(dateTimeRange, 30)
      arrayHelper.populateTestArray(getExample4Array(), 16, bodyCountList)

      generatorParameters.getShiftDate() >> shiftDate

      plannerSettings.getGenerateLongShifts() >> false
      plannerSettings.getMinShift() >> 4
      plannerSettings.getMaxShift() >> 8

      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED

      def existingScheduledShift = new PlannedShift(job: assignment, startDateTime: ldt(2013, 8, 26, 8, 0), endDateTime: ldt(2013, 8, 26, 16, 0),
                                                    shiftType: PlanType.FORECAST)
      def existingShiftWithPendingRequest = new PlannedShift(job: assignment, startDateTime: ldt(2013, 8, 26, 8, 0), endDateTime: ldt(2013, 8, 26, 16, 0),
                                                             shiftType: PlanType.FORECAST)

      plannerModel.getScheduledPlannedShiftsForJob(assignment) >> [existingScheduledShift]
      plannerModel.getPlannedShiftsWithPendingRequestsForJob(assignment) >> [existingShiftWithPendingRequest]

      when:
      def plannedShifts = plannedShiftRecordCreator.createDoNotAttemptToMatchExisting(bodyCountList, generatorParameters)

      then: "Two planned shifts are returned, the first for Type = Forecast, and the second for the Type = Original"
      plannedShifts.size() == 2
      plannedShifts[0].shiftType == PlanType.FORECAST
      plannedShifts[1].shiftType == PlanType.ORIGINAL

   }

   def getExample1Array() {
      return [1, 1, 2, 2, 4, 3, 2, 2, 1, 1, 1, 1, 2, 1, 1, 1]
   }

   def getExample2Array() {
      return [1, 1, 2, 2, 4, 3, 2, 2, 1, 1, 1, 1, 2, 1, 1, 1]
   }

   def getExample3Array() {
      return [1, 1, 2, 2, 4, 3, 2, 2, 1, 1, 1, 1, 2, 1, 1, 2, 1, 1, 1, 1, 2, 2, 2, 1]
   }

   def getExample4Array() {
      return [1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1]
   }
}
