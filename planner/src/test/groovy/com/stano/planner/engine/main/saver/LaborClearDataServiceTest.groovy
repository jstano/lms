package com.stano.planner.engine.main.saver

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.util.Progress
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.entities.ShiftType
import com.stano.planner.engine.repositories.EmployeeShiftDAO
import com.stano.planner.engine.repositories.EmployeeShiftRequestDAO
import com.stano.planner.engine.repositories.PlannedShiftDAO
import com.stano.planner.engine.repositories.WorkContentDAO
import com.stano.planner.engine.repositories.WorkContentLogDAO
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.EmployeeShiftRequest
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.Property
import java.time.LocalDate
import spock.lang.Specification

public class LaborClearDataServiceTest extends Specification {

   void testClearDataProjectedNoClearSchedules() {

      def dateRange = ArbitraryDateRange.of(LocalDate.of(2013, 1, 1))

      def planTypes = [FORECAST, ORIGINAL]

      def jobIDs = [1, 2, 3]

      def laborStructure = Mock(LaborStructure)
      laborStructure.getJobIds() >> jobIDs

      def progress = Mock(Progress)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getProperty() >> new Property(ID: 101)
      plannerModel.getDates() >> dateRange
      plannerModel.getLaborStructure() >> laborStructure
      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED
      plannerModel.isClearSchedules() >> false
      plannerModel.getProgress() >> progress
      plannerModel.getPlanTypes() >> planTypes
      PlannedShift plannedShift1 = new PlannedShift(ID: 97, job: new Assignment(id: 767))
      PlannedShift plannedShift2 = new PlannedShift(ID: 98, job: new Assignment(id: 768))

      def workContentDAO = Mock(WorkContentDAO)
      def plannedShiftDAO = Mock(PlannedShiftDAO)
      def employeeShiftDAO = Mock(EmployeeShiftDAO)
      def workContentLogDAO = Mock(WorkContentLogDAO)
      def employeeShiftRequestDAO = Mock(EmployeeShiftRequestDAO)

      def nonEventLaborClearDataService = new NonEventLaborClearDataService()
      nonEventLaborClearDataService.workContentDAO = workContentDAO
      nonEventLaborClearDataService.plannedShiftDAO = plannedShiftDAO
      nonEventLaborClearDataService.employeeShiftDAO = employeeShiftDAO
      nonEventLaborClearDataService.workContentLogDAO = workContentLogDAO
      nonEventLaborClearDataService.employeeShiftRequestDAO = employeeShiftRequestDAO

      when:
      nonEventLaborClearDataService.clearData(plannerModel, jobIDs)

      then:
      1 * plannerModel.clearJobLaborDataForJobsAndDates()

      then:
      1 * workContentDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);

      then:
      1 * workContentLogDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);

      then:
      1 * plannedShiftDAO.getAllUnscheduledForJobsAndGeneratedFromDates(101, jobIDs, dateRange, planTypes) >> [plannedShift1, plannedShift2]

      then:
      1 * employeeShiftRequestDAO.getPendingRequestsForPlannedShifts([plannedShift1, plannedShift2]) >> [new EmployeeShiftRequest(plannedShift: plannedShift1)]

      then:
      1 * plannedShiftDAO.bulkDeleteByShiftID(*_) >> {args ->
         assert args[0].size() == 1
         assert args[0][0] == plannedShift2.ID
      }

      then:
      0 * employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, _ as ShiftType);
   }

   void testClearDataProjectedClearSchedules() {

      def dateRange = ArbitraryDateRange.of(LocalDate.of(2013, 1, 1))

      def planTypes = [FORECAST, ORIGINAL]

      def jobIDs = [1, 2, 3]

      def progress = Mock(Progress)

      def laborStructure = Mock(LaborStructure)
      laborStructure.getJobIds() >> jobIDs

      def plannerModel = Mock(PlannerModel)
      plannerModel.getProperty() >> new Property(ID: 101)
      plannerModel.getDates() >> dateRange
      plannerModel.getLaborStructure() >> laborStructure
      plannerModel.getPlannerMode() >> PlannerMode.PROJECTED
      plannerModel.isClearSchedules() >> true
      plannerModel.getProgress() >> progress
      plannerModel.getPlanTypes() >> planTypes

      PlannedShift plannedShift1 = new PlannedShift(ID: 97)
      PlannedShift plannedShift2 = new PlannedShift(ID: 98)

      def workContentDAO = Mock(WorkContentDAO)
      def plannedShiftDAO = Mock(PlannedShiftDAO)
      def employeeShiftDAO = Mock(EmployeeShiftDAO)
      def workContentLogDAO = Mock(WorkContentLogDAO)
      def employeeShiftRequestDAO = Mock(EmployeeShiftRequestDAO)

      def nonLaborClearDataService = new NonEventLaborClearDataService()
      nonLaborClearDataService.workContentDAO = workContentDAO
      nonLaborClearDataService.plannedShiftDAO = plannedShiftDAO
      nonLaborClearDataService.employeeShiftDAO = employeeShiftDAO
      nonLaborClearDataService.workContentLogDAO = workContentLogDAO
      nonLaborClearDataService.employeeShiftRequestDAO = employeeShiftRequestDAO

      when:
      nonLaborClearDataService.clearData(plannerModel, jobIDs)

      then:
      1 * employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, ShiftType.SCHEDULE);
      1 * employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, ShiftType.GENERATED);

      then:
      1 * plannerModel.clearJobLaborDataForJobsAndDates()

      then:
      1 * workContentDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);

      then:
      1 * workContentLogDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);

      then:
      0 * employeeShiftRequestDAO.getPendingRequestsForPlannedShifts([plannedShift1, plannedShift2])

      then:
      1 * plannedShiftDAO.getAllUnscheduledForJobsAndGeneratedFromDates(101, jobIDs, dateRange, planTypes) >> [plannedShift1, plannedShift2]

      then:
      1 * plannedShiftDAO.bulkDeleteByShiftID(*_) >> {args ->
         assert args[0].size() == 2
         assert args[0][0] == plannedShift1.ID
         assert args[0][1] == plannedShift2.ID
      }
   }

   void testClearDataStandardClearSchedules() {

      def dateRange = ArbitraryDateRange.of(LocalDate.of(2013, 1, 1))

      def planTypes = [STANDARD]

      def jobIDs = [1, 2, 3]

      def laborStructure = Mock(LaborStructure)
      laborStructure.getJobIds() >> jobIDs

      def progress = Mock(Progress)

      def plannerModel = Mock(PlannerModel)
      plannerModel.getProperty() >> new Property(ID: 101)
      plannerModel.getDates() >> dateRange
      plannerModel.getLaborStructure() >> laborStructure
      plannerModel.getPlannerMode() >> PlannerMode.STANDARD
      plannerModel.isClearSchedules() >> true
      plannerModel.getProgress() >> progress
      plannerModel.getPlanTypes() >> planTypes

      PlannedShift plannedShift1 = new PlannedShift(ID: 97)
      PlannedShift plannedShift2 = new PlannedShift(ID: 98)

      def workContentDAO = Mock(WorkContentDAO)
      def plannedShiftDAO = Mock(PlannedShiftDAO)
      def employeeShiftDAO = Mock(EmployeeShiftDAO)
      def workContentLogDAO = Mock(WorkContentLogDAO)
      def employeeShiftRequestDAO = Mock(EmployeeShiftRequestDAO)

      def nonLaborClearDataService = new NonEventLaborClearDataService()
      nonLaborClearDataService.workContentDAO = workContentDAO
      nonLaborClearDataService.plannedShiftDAO = plannedShiftDAO
      nonLaborClearDataService.employeeShiftDAO = employeeShiftDAO
      nonLaborClearDataService.workContentLogDAO = workContentLogDAO
      nonLaborClearDataService.employeeShiftRequestDAO = employeeShiftRequestDAO

      when:
      nonLaborClearDataService.clearData(plannerModel, jobIDs)

      then:
      1 * plannerModel.clearJobLaborDataForJobsAndDates()

      then:
      1 * workContentDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);

      then:
      1 * workContentLogDAO.clearAllForJobsAndDates(jobIDs, dateRange, planTypes);

      then:
      0 * employeeShiftRequestDAO.getPendingRequestsForPlannedShifts([plannedShift1, plannedShift2])

      then:
      1 * plannedShiftDAO.getAllUnscheduledForJobsAndGeneratedFromDates(101, jobIDs, dateRange, planTypes) >> [plannedShift1, plannedShift2]

      then:
      1 * plannedShiftDAO.bulkDeleteByShiftID(*_) >> {args ->
         assert args[0].size() == 2
         assert args[0][0] == plannedShift1.ID
         assert args[0][1] == plannedShift2.ID
      }

      then:
      0 * employeeShiftDAO.bulkDeleteEmployeeShiftsForJobsInCurrentProperty(jobIDs, dateRange, _ as ShiftType);
   }
}
