package com.stano.planner.engine.main.loader.plannedshift

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.LaborStructure
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.repositories.PlannedShiftDAO
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.PlannedShift
import com.stano.planner.engine.entities.Property
import java.time.LocalDate
import spock.lang.Specification

public class PlannedShiftLoaderTest extends Specification {

   def "test load"() {

      def property = new Property()
      def jobIDs = [101, 102]
      def dateRange = ArbitraryDateRange.of(LocalDate.of(2014, 1, 1))

      def job1 = new Assignment(ID: 101)
      def job2 = new Assignment(ID: 102)

      def ps1 = new PlannedShift(job: job1)
      def ps2 = new PlannedShift(job: job1)
      def ps3 = new PlannedShift(job: job2)
      def ps4 = new PlannedShift(job: job2)
      def ps5 = new PlannedShift(job: job2)

      def laborStructure = Mock(LaborStructure)
      laborStructure.getJobIds() >> jobIDs

      def plannerModel = new PlannerModel()
      plannerModel.property = property
      plannerModel.laborStructure = laborStructure
      plannerModel.dates = dateRange

      def plannedShiftDAO = Mock(PlannedShiftDAO)
      plannedShiftDAO.loadScheduledPlannedShiftsForJobsAndDates(property, jobIDs, dateRange) >> [101: [ps1, ps2],
                                                                                       102: [ps3, ps4, ps5]]

      def plannedShiftLoader = new PlannedShiftLoader()
      plannedShiftLoader.plannedShiftDAO = plannedShiftDAO

      when:
      plannedShiftLoader.loadScheduled(plannerModel)

      then:
      plannerModel.getScheduledPlannedShiftsForJob(job1).size() == 2
      plannerModel.getScheduledPlannedShiftsForJob(job1).get(0).job.ID == 101
      plannerModel.getScheduledPlannedShiftsForJob(job1).get(1).job.ID == 101

      plannerModel.getScheduledPlannedShiftsForJob(job2).size() == 3
      plannerModel.getScheduledPlannedShiftsForJob(job2).get(0).job.ID == 102
      plannerModel.getScheduledPlannedShiftsForJob(job2).get(1).job.ID == 102
      plannerModel.getScheduledPlannedShiftsForJob(job2).get(2).job.ID == 102
   }
}
