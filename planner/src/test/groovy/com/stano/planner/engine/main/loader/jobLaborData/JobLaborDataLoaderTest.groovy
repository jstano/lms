package com.stano.planner.engine.main.loader.jobLaborData

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ExistingJobLaborData
import com.stano.planner.engine.main.model.LaborStructure
import com.unifocus.framework.daterange.ArbitraryDateRange
import com.stano.planner.engine.repositories.JobLaborDataDAO
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.JobLaborData
import java.time.LocalDate
import spock.lang.Specification

class JobLaborDataLoaderTest extends Specification {

   def "should load the Planner Model correctly" () {

      def laborStructure = Mock(LaborStructure)
      def jobLaborDataDAO = Mock(JobLaborDataDAO)
      def assignment1 = new Assignment(id: 101)
      def assignment2 = new Assignment(id: 103)
      def testDate = LocalDate.of(2016, 3, 22)

      laborStructure.getJobIds() >> [101, 102, 103, 104]

      def dates = ArbitraryDateRange.of(LocalDate.of(2016, 3, 20), LocalDate.of(2016, 3, 27))
      jobLaborDataDAO.loadForJobsAndDates([101, 102, 103, 104], dates) >> [new JobLaborData(id: 101, job: assignment1, date: testDate, forecastHours: 3.4, standardHours: 4.5),
                                                                           new JobLaborData(id: 102, job: assignment2, date: testDate.plusDays(2), forecastHours: 13.4, standardHours: 14.5),
                                                                           new JobLaborData(id: 103, job: assignment1, date: testDate.plusDays(1), forecastHours: 23.4, standardHours: 24.5)]

      given: "a planner model fir the labor structure and dates setup in it"
      def plannerModel = new PlannerModel()
      plannerModel.setDates(dates)
      plannerModel.setLaborStructure(laborStructure)

      when: "the JobLaborDataLoader is asked to load"
      def loader = new JobLaborDataLoader()
      loader.jobLaborDataDAO = jobLaborDataDAO
      loader.load(plannerModel)

      then: "then the plannerModel now contains the existing jobLaborData"
      plannerModel.existingJobLaborDataByJobId.size() == 2
      Optional<ExistingJobLaborData> result = plannerModel.getExistingJobLaborData(assignment1.getID())
      result.get().jobLaborDataByDate.size() == 2
      with(result.get().getJobLaborData(testDate)) {
         assert it.get().forecastHours == 3.4
         assert it.get().standardHours == 4.5
      }
      with(result.get().getJobLaborData(testDate.plusDays(1))) {
         assert it.get().forecastHours == 23.4
         assert it.get().standardHours == 24.5
      }
      result.get().getJobLaborData(testDate.plusDays(2)).empty()

      Optional<ExistingJobLaborData> result2 = plannerModel.getExistingJobLaborData(assignment2.getID())
      result2.get().jobLaborDataByDate.size() == 1
      result2.get().getJobLaborData(testDate).empty()
      result2.get().getJobLaborData(testDate.plusDays(1)).empty()
      with(result2.get().getJobLaborData(testDate.plusDays(2))) {
         assert it.get().forecastHours == 13.4
         assert it.get().standardHours == 14.5
      }
   }
}
