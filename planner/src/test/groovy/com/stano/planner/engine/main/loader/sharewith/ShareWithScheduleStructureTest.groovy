package com.stano.planner.engine.main.loader.sharewith


import com.unifocus.framework.datetimerange.DateTimeRange
import com.stano.planner.engine.entities.Assignment
import com.stano.planner.engine.entities.Employee
import com.stano.planner.engine.entities.ShareWithSchedule
import java.time.LocalDateTime
import java.time.LocalTime
import spock.lang.Specification

public class ShareWithScheduleStructureTest extends Specification {

   def assignment = Mock(Assignment)
   def job = Mock(Assignment)

   def testShareWithList() {
      ShareWithScheduleStructure shareWithScheduleStructure = new ShareWithScheduleStructure()
      def employee1 = new Employee();
      employee1.setName(" Employee One")
      assignment.setName("Assignment One")
      job.setName("Job One")

      def employee2 = new Employee();
      employee2.setName(" Employee Two")

      def assignment2 = Mock(Assignment)
      def job2 = Mock(Assignment)
      assignment2.setName("Assignment Two")
      job2.setName("Job Two")


      def shareWithSchedule1 = new ShareWithSchedule()
      shareWithSchedule1.dayOfWeek = FRI
      shareWithSchedule1.employee = employee1
      shareWithSchedule1.assignment = assignment
      shareWithSchedule1.job = job
      shareWithSchedule1.startTime = LocalTime.of(5, 30)
      shareWithSchedule1.endTime = LocalTime.of(14, 15)
      shareWithScheduleStructure.getShareWithScheduleList().add(shareWithSchedule1)

      def shareWithSchedule2 = new ShareWithSchedule()
      shareWithSchedule2.dayOfWeek = WED
      shareWithSchedule2.employee = employee2
      shareWithSchedule2.assignment = assignment2
      shareWithSchedule2.job = job2
      shareWithSchedule2.startTime = LocalTime.of(9, 0)
      shareWithSchedule2.endTime = LocalTime.of(16, 45)
      shareWithScheduleStructure.getShareWithScheduleList().add(shareWithSchedule2)

      when:
      def shareWithList = shareWithScheduleStructure.getShareWithScheduleList()

      then:
      shareWithList[0].startTime == LocalTime.of(5, 30)
      shareWithList[0].endTime == LocalTime.of(14, 15)
      shareWithList[0].dayOfWeek == FRI
      shareWithList[0].employee.name == employee1.name
      shareWithList[0].assignment.name == assignment.name
      shareWithList[0].job.name == job.name

      shareWithList[1].startTime == LocalTime.of(9, 0)
      shareWithList[1].endTime == LocalTime.of(16, 45)
      shareWithList[1].dayOfWeek == WED
      shareWithList[1].employee.name == employee2.name
      shareWithList[1].assignment.name == assignment2.name
      shareWithList[1].job.name == job2.name
   }

   def "test filtering of schedules by job and assignments"() {

      ShareWithScheduleStructure shareWithScheduleStructure = new ShareWithScheduleStructure()

      def assignment0 = new Assignment();
      assignment0.setName("Assignment Zero")
      assignment0.setID(assignment0Id)

      def assignment1 = new Assignment();
      assignment1.setName("Assignment One")
      assignment1.setID(assignment1Id)

      def assignment2 = new Assignment()
      assignment2.setName("Assignment Two")
      assignment2.setID(assignment2Id)

      def job0 = new Assignment()
      job0.setName("Job Zero")
      job0.setID(job0Id)

      def job1 = new Assignment()
      job1.setName("Job One")
      job1.setID(job1Id)

      def job2 = new Assignment()
      job2.setName("Job Two")
      job2.setID(job2Id)

      def shareWithSchedule1 = new ShareWithSchedule()
      shareWithSchedule1.setID(1)
      shareWithSchedule1.setDayOfWeek(dayOfWeek1)
      shareWithSchedule1.setAssignment(assignment1)
      shareWithSchedule1.setJob(job1)
      shareWithSchedule1.setStartTime(LocalTime.of(5, 30))
      shareWithSchedule1.setEndTime(LocalTime.of(14, 15))
      shareWithScheduleStructure.getShareWithScheduleList().add(shareWithSchedule1)

      def shareWithSchedule2 = new ShareWithSchedule()
      shareWithSchedule2.setID(2)
      shareWithSchedule2.setDayOfWeek(dayOfWeek2)
      shareWithSchedule2.setAssignment(assignment2)
      shareWithSchedule2.setJob(job2)
      shareWithSchedule2.setStartTime(LocalTime.of(9, 0))
      shareWithSchedule2.setEndTime(LocalTime.of(16, 45))
      shareWithScheduleStructure.getShareWithScheduleList().add(shareWithSchedule2)

      def startDateTime = LocalDateTime.of(2014, 1, 20, 7, 0)
      def endDateTime = LocalDateTime.of(2014, 1, 20, 17, 0)
      def dateRange = new DateTimeRange(startDateTime, endDateTime)

      when:
      def jobOneSchedules = shareWithScheduleStructure.get(job0, assignment0, dateRange)

      then:
      scheduleSize == jobOneSchedules.size

      where:
      scheduleSize | dayOfWeek1 | dayOfWeek2 | job0Id | job1Id | job2Id | assignment0Id | assignment1Id | assignment2Id
      0            | FRI        | WED        | 0      | 1      | 2      | 1             | 0             | 0
      0            | FRI        | WED        | 0      | 0      | 2      | 0             | 0             | 0
      0            | FRI        | WED        | 0      | 0      | 0      | 0             | 0             | 0
      1            | MON        | WED        | 0      | 1      | 2      | 0             | 0             | 0
      1            | MON        | WED        | 0      | 0      | 0      | 0             | 0             | 0
      2            | MON        | MON        | 1      | 1      | 1      | 0             | 0             | 0
      2            | MON        | MON        | 1      | 1      | 1      | 1             | 0             | 0
      2            | MON        | MON        | 1      | 1      | 1      | 1             | 1             | 0
      2            | MON        | MON        | 1      | 1      | 1      | 1             | 0             | 1
      2            | MON        | MON        | 1      | 1      | 1      | 1             | 1             | 1
   }

   def "test removal of ShareWithSchedules "() {
      ShareWithScheduleStructure shareWithScheduleStructure = new ShareWithScheduleStructure()

      def assignment0 = new Assignment();
      assignment0.setName("Assignment Zero")
      assignment0.setID(0)

      def assignment1 = new Assignment();
      assignment1.setName("Assignment One")
      assignment1.setID(1)

      def assignment2 = new Assignment()
      assignment2.setName("Assignment Two")
      assignment2.setID(2)

      def job0 = new Assignment()
      job0.setName("Job Zero")
      job0.setID(0)

      def job1 = new Assignment()
      job1.setName("Job One")
      job1.setID(1)

      def job2 = new Assignment()
      job2.setName("Job Two")
      job2.setID(2)

      def startTime = LocalTime.of(5, 30)
      def endTime = LocalTime.of(14, 15)

      def shareWithSchedule1 = new ShareWithSchedule()
      shareWithSchedule1.setID(1)
      shareWithSchedule1.setDayOfWeek(FRI)
      shareWithSchedule1.setAssignment(assignment1)
      shareWithSchedule1.setJob(job1)
      shareWithSchedule1.setStartTime(startTime)
      shareWithSchedule1.setEndTime(endTime)
      shareWithScheduleStructure.getShareWithScheduleList().add(shareWithSchedule1)

      def shareWithSchedule2 = new ShareWithSchedule()
      shareWithSchedule2.setID(2)
      shareWithSchedule2.setDayOfWeek(WED)
      shareWithSchedule2.setAssignment(assignment2)
      shareWithSchedule2.setJob(job2)
      shareWithSchedule2.setStartTime(LocalTime.of(9, 0))
      shareWithSchedule2.setEndTime(LocalTime.of(16, 45))
      shareWithScheduleStructure.getShareWithScheduleList().add(shareWithSchedule2)

      when:
      shareWithScheduleStructure.remove(shareWithSchedule2)

      then:
      1 == shareWithScheduleStructure.getShareWithScheduleList().size()
      shareWithScheduleStructure.shareWithScheduleList[0].dayOfWeek == FRI
      shareWithScheduleStructure.shareWithScheduleList[0].assignment == assignment1
      shareWithScheduleStructure.shareWithScheduleList[0].job == job1
      shareWithScheduleStructure.shareWithScheduleList[0].startTime == startTime
      shareWithScheduleStructure.shareWithScheduleList[0].endTime == endTime
   }
}
