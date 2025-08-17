package com.stano.planner.engine.main.model


import com.stano.planner.engine.entities.PlanType
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.JobLaborData
import java.time.LocalDate
import spock.lang.Shared
import spock.lang.Specification

class ExistingJobLaborDataTest extends Specification {

   @Shared def testDate = LocalDate.of(2016, 3, 22)
   def assignment = new Assignment(id: 1001)
   @Shared def jobLaborDataList = [new JobLaborData(id: 101, job: assignment, date: testDate, forecastHours: 3.4, standardHours: 4.5),
                              new JobLaborData(id: 102, job: assignment, date: testDate.plusDays(2), forecastHours: 13.4, standardHours: 14.5),
                              new JobLaborData(id: 103, job: assignment, date: testDate.plusDays(1), forecastHours: 23.4, standardHours: 24.5)]

   def "new class is instantiated correctly" () {

      when: "a new object is instantiated with a jobid and list"
      def existingJobLaborData = new ExistingJobLaborData(1001, jobLaborDataList)

      then: "the data is loaded correctly"
      existingJobLaborData.jobId == assignment.id
      existingJobLaborData.jobLaborDataByDate.size() == 3
      with(existingJobLaborData.jobLaborDataByDate.get(testDate)) {
         assert it.id == jobLaborDataList[0].id
         assert it.job == jobLaborDataList[0].job
         assert it.date == jobLaborDataList[0].date
         assert it.forecastHours == jobLaborDataList[0].forecastHours
         assert it.standardHours == jobLaborDataList[0]. standardHours
      }
      with(existingJobLaborData.jobLaborDataByDate.get(testDate.plusDays(1))) {
         assert it.id == jobLaborDataList[2].id
         assert it.job == jobLaborDataList[2].job
         assert it.date == jobLaborDataList[2].date
         assert it.forecastHours == jobLaborDataList[2].forecastHours
         assert it.standardHours == jobLaborDataList[2]. standardHours
      }
      with(existingJobLaborData.jobLaborDataByDate.get(testDate.plusDays(2))) {
         assert it.id == jobLaborDataList[1].id
         assert it.job == jobLaborDataList[1].job
         assert it.date == jobLaborDataList[1].date
         assert it.forecastHours == jobLaborDataList[1].forecastHours
         assert it.standardHours == jobLaborDataList[1]. standardHours
      }
   }

   def "a new class can be instantied correctly with an empty list"() {
      when:
      def existingJobLaborData = new ExistingJobLaborData(assignment.getID(), Collections.EMPTY_LIST)

      then:
      existingJobLaborData.jobLaborDataByDate.size() == 0
      existingJobLaborData.getJobLaborData(testDate).empty()

   }

   def "the labor data is retrieved correctly" () {
      given: "a new object is instantiated with a jobid and list"
      def existingJobLaborData = new ExistingJobLaborData(1001, jobLaborDataList)

      expect: "the correct value to be returned when requested"
      result == existingJobLaborData.getJobLaborData(date)

      where:
      date                  | result
      testDate              | Optional.of(jobLaborDataList[0])
      testDate.plusDays(1)  | Optional.of(jobLaborDataList[2])
      testDate.plusDays(2)  | Optional.of(jobLaborDataList[1])
      testDate.minusDays(1) | Optional.empty()
      testDate.plusDays(3)  | Optional.empty()
   }

   def "the labor data is updated correctly" () {
      given: "a new object is instantiated with a jobid and list"
      def existingJobLaborData = new ExistingJobLaborData(1001, jobLaborDataList)

      when: "a entity is added, then a new one is added to the list"
      def newData = new JobLaborData(id: 201, job: new Assignment(), date: testDate.plusDays(5), forecastHours: 103.4, standardHours: 104.5)
      existingJobLaborData.addJobLaborData(newData)

      then: "it now exists"
      def result = existingJobLaborData.getJobLaborData(testDate.plusDays(5))
      result.present
      with(result.get()) {
         assert it.id == newData.id
         assert it.job == newData.job
         assert it.date == newData.date
         assert it.forecastHours == newData.forecastHours
         assert it.standardHours == newData. standardHours
      }
   }

   def "Clearing the data works as expected"() {
      given: "a new object is instantiated with a jobid and list"
      def existingJobLaborData = new ExistingJobLaborData(1001, [new JobLaborData(id: 101, job: assignment, date: testDate, forecastHours: 3.4, standardHours: 4.5),
                                                                 new JobLaborData(id: 102, job: assignment, date: testDate.plusDays(2), forecastHours: 13.4, standardHours: 14.5),
                                                                 new JobLaborData(id: 103, job: assignment, date: testDate.plusDays(1), forecastHours: 23.4, standardHours: 24.5)])

      when:
      existingJobLaborData.clearDataForTypes(planTypes)

      then:
      def jld1 = existingJobLaborData.getJobLaborData(testDate)
      def jld2 = existingJobLaborData.getJobLaborData(testDate.plusDays(1))
      def jld3 = existingJobLaborData.getJobLaborData(testDate.plusDays(2))

      if (planTypes.contains(PlanType.FORECAST)) {
         assert jld1.get().forecastHours == null
         assert jld2.get().forecastHours == null
         assert jld3.get().forecastHours == null
      } else {
         assert jld1.get().forecastHours != null
         assert jld2.get().forecastHours != null
         assert jld3.get().forecastHours != null
      }

      if (planTypes.contains(PlanType.STANDARD)) {
         assert jld1.get().standardHours == null
         assert jld2.get().standardHours == null
         assert jld3.get().standardHours == null
      } else {
         assert jld1.get().standardHours != null
         assert jld2.get().standardHours != null
         assert jld3.get().standardHours != null
      }

      where:
      planTypes << [[PlanType.FORECAST], [PlanType.STANDARD], [PlanType.FORECAST, PlanType.STANDARD], [PlanType.GENERATED]]
   }
}
