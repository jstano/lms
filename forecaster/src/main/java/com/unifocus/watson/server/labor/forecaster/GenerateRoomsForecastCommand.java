package com.unifocus.watson.server.labor.forecaster;

import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.daterange.DateRange;
import com.unifocus.tbx.core.progress.OutputStreamProgress;
import com.unifocus.tbx.core.progress.Progress;
import com.unifocus.tbx.db.Connection;
import com.unifocus.tbx.hibernate.HibernateConnection;
import com.unifocus.watson.common.enums.WatsonTaskKey;
import com.unifocus.watson.server.command.WatsonLaborTaskCommand;
import com.unifocus.watson.server.labor.engine.EngineMain;
import com.unifocus.watson.shared.WatsonServerSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.ObjectOutputStream;

@Component
@Scope("prototype")
public class GenerateRoomsForecastCommand extends WatsonLaborTaskCommand {

   public GenerateRoomsForecastCommand(DateRange dateRange) {

      this.dateRange = dateRange;
   }

   public GenerateRoomsForecastCommand(Progress progress, DateRange dateRange) {

      this.progress = progress;
      this.dateRange = dateRange;
   }

   @Override
   public Object execute() {

      try {
         ObjectOutputStream outputStream = null;

         if (progress == null) {
            outputStream = new ObjectOutputStream(httpServletResponse.getOutputStream());
            progress = new OutputStreamProgress(outputStream);
         }

         Connection connection = new HibernateConnection(getSession());

         try {
            TDate startDate = new TDate(dateRange.getStartDate());
            TDate endDate = new TDate(dateRange.getEndDate());

            EngineMain.getInstance(watsonSession, connection, progress).generateRoomsForecast(startDate, endDate);
         }
         catch (Exception x) {
            progress.propagateException(x);
         }
         finally {
            connection.close();

            if (outputStream != null) {
               outputStream.close();
            }
         }

         return null;
      }
      catch (IOException x) {
         throw new RuntimeException(x);
      }
   }

   @Override
   public WatsonTaskKey getWatsonTaskKey() {

      return WatsonTaskKey.GENERATE_ROOMS_FORECAST;
   }

   @Override
   public String getWatsonTaskNotes() {

      StringBuilder str = new StringBuilder();

      str.append("Start Date:");
      str.append(dateRange.getStartDate());
      str.append(", End Date:");
      str.append(dateRange.getEndDate());

      return str.toString();
   }

   private DateRange dateRange;
   private Progress progress;

   @Resource
   private HttpServletResponse httpServletResponse;

   @Autowired
   private WatsonServerSession watsonSession;
}
