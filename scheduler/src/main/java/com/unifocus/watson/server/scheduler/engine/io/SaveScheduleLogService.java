package com.unifocus.watson.server.scheduler.engine.io;

import com.unifocus.tbx.core.FileServices;
import com.unifocus.tbx.core.datetime.DateTimeServices;
import com.unifocus.watson.server.dao.ReportLibraryDAO;
import com.unifocus.watson.server.hibernate.entity.ReportLibrary;
import com.unifocus.watson.server.scheduler.engine.model.ScheduleModel;
import com.unifocus.watson.server.scheduler.engine.model.logging.JobScheduleLog;
import com.unifocus.watson.server.scheduler.engine.process.variable.filters.EmployeeFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.zip.GZIPOutputStream;

@Component
@Scope("prototype")
public class SaveScheduleLogService {

   @Autowired private ReportLibraryDAO reportLibraryDAO;

   private DateTimeServices dateTimeServices = new DateTimeServices();
   private FileServices fileServices = new FileServices();

   private static final String GENERATE_SCHEDULES_LOG = "Generate Schedules Log";

   public void saveScheduleLogs(ScheduleModel scheduleModel) {

      reportLibraryDAO.save(createReportContent(scheduleModel));
   }

   private ReportLibrary createReportContent(ScheduleModel scheduleModel) {

      try {
         File file = fileServices.createTempFile("schedule_log_", ".xml.gz");

         try {
            saveToTempFile(scheduleModel.getJobScheduleLogs(), file);

            return createReportLibraryEntry(scheduleModel, readFromTempFile(file));
         }
         finally {
            file.delete();
         }
      }
      catch (IOException x) {

         throw new RuntimeException(x);
      }
   }

   private void saveToTempFile(List<JobScheduleLog> jobScheduleLogs, File file) throws IOException {

      PrintWriter printWriter = new PrintWriter(new GZIPOutputStream(new FileOutputStream(file)));

      try {
         ScheduleLogWriter scheduleLogWriter = new ScheduleLogWriter();

         scheduleLogWriter.outputHeader(printWriter);

         for (JobScheduleLog jobScheduleLog : jobScheduleLogs) {

            for (EmployeeFilter employeeFilter : jobScheduleLog.getEmployeeFilters()) {

               scheduleLogWriter.outputScheduleLog(jobScheduleLog.getScheduleLog(employeeFilter), printWriter);
            }
         }

         scheduleLogWriter.outputFooter(printWriter);
      }
      finally {
         printWriter.close();
      }
   }

   private byte[] readFromTempFile(File file) throws IOException {

      FileInputStream fileInputStream = new FileInputStream(file);
      try {

      byte[] fileData = new byte[fileInputStream.available()];

      fileInputStream.read(fileData);

      return fileData;
      }
      finally {

         fileInputStream.close();
      }
   }

   private ReportLibrary createReportLibraryEntry(ScheduleModel scheduleModel, byte[] reportData) {

      ReportLibrary reportLibrary = new ReportLibrary();

      reportLibrary.setProperty(scheduleModel.getProperty());
      reportLibrary.setReportName(GENERATE_SCHEDULES_LOG);
      reportLibrary.setGeneratedDateTime(dateTimeServices.currentDateTime());
      reportLibrary.setReportType("xml");
      reportLibrary.setReportData(reportData);
      reportLibrary.setHtmlReportData(reportData);
      reportLibrary.setStartDate(scheduleModel.getDateRange().getStartDate());
      reportLibrary.setEndDate(scheduleModel.getDateRange().getEndDate());

      return reportLibrary;
   }
}
