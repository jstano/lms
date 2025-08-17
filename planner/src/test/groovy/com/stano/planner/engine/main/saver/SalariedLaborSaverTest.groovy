package com.stano.planner.engine.main.saver

import com.stano.planner.engine.main.PlannerModel
import com.stano.planner.engine.main.model.ExistingJobLaborData
import com.stano.planner.engine.main.model.LaborStructure
import com.stano.planner.engine.entities.PlannerMode
import com.stano.planner.engine.repositories.JobLaborDataDAO
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.JobLaborData
import com.stano.planner.engine.entities.Property
import java.time.LocalDate
import spock.lang.Specification

public class SalariedLaborSaverTest extends Specification {

   def testSaveSalariedHours() {

      def testDate = LocalDate.of(2016, 3, 23)
      def jobIDs = [1, 2, 3]
      def property = new Property()

      def job1 = new Assignment(id: 1, property: property)

      def existingJobLaborData = new ExistingJobLaborData(1001, [new JobLaborData(id: 101, property: property, job: job1, date: testDate, forecastHours: 3.4, standardHours: 4.5),
                                                                 new JobLaborData(id: 102, property: property, job: job1, date: testDate.plusDays(2), forecastHours: 13.4, standardHours: 14.5)])
      def laborStructure = Mock(LaborStructure)
      laborStructure.getJobIds() >> jobIDs

      def jobLaborDataDAO = Mock(JobLaborDataDAO)

      def plannerModel = new PlannerModel(laborStructure: laborStructure, plannerMode: PlannerMode.PROJECTED,
                                          existingJobLaborDataByJobId: [(job1.getID()): existingJobLaborData],
                                          currentAssignment: job1)

      def jobLaborDataToSave1 = new JobLaborData(property: property, job: job1, date: testDate, forecastHours: 44.5)
      def jobLaborDataToSave2 = new JobLaborData(property: property, job: job1, date: testDate.plusDays(1), forecastHours: 54.5)
      def jobLaborDataToSave3 = new JobLaborData(property: property, job: job1, date: testDate.plusDays(2), forecastHours: 64.5)


      def jobLaborDataListToSave = [jobLaborDataToSave1,jobLaborDataToSave2,jobLaborDataToSave3]

      def salariedLaborSaver = new SalariedLaborSaver()
      salariedLaborSaver.jobLaborDataDAO = jobLaborDataDAO

      when:
      salariedLaborSaver.saveSalariedHours(plannerModel, jobLaborDataListToSave)

      then:
      1 * jobLaborDataDAO.save(_) >> { args ->
         assert args[0].property == property
         assert args[0].job == job1
         assert args[0].date == testDate.plusDays(1)
         assert args[0].forecastHours == null
         assert args[0].standardHours == null
         args[0]
      }

      then:
      with(existingJobLaborData.getJobLaborData(testDate).get()) {
         it.job == job1
         it.date == testDate
         it.forecastHours == 44.5
         it.standardHours == 4.5
      }
      with(existingJobLaborData.getJobLaborData(testDate.plusDays(1)).get()) {
         it.job == job1
         it.date == testDate.plusDays(1)
         it.forecastHours == 54.5
         it.standardHours == null
      }
      with(existingJobLaborData.getJobLaborData(testDate.plusDays(2)).get()) {
         it.job == job1
         it.date == testDate.plusDays(2)
         it.forecastHours == 64.5
         it.standardHours == 14.5
      }

   }
}
