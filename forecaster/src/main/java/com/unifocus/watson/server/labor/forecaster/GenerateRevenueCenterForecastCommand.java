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

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.ObjectOutputStream;

@Component
@Scope("prototype")
public class GenerateRevenueCenterForecastCommand extends WatsonLaborTaskCommand {

   @Autowired
   private HttpServletResponse httpServletResponse;
   @Autowired
   private WatsonServerSession watsonSession;

   private final DateRange dateRange;
   private Progress progress;

   public GenerateRevenueCenterForecastCommand(DateRange dateRange) {

      this.dateRange = dateRange;
   }

   public GenerateRevenueCenterForecastCommand(Progress progress, DateRange dateRange) {

      this.dateRange = dateRange;
      this.progress = progress;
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

            EngineMain.getInstance(watsonSession, connection, progress).generateRevenueCenterForecast(startDate, endDate, null, true);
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

      return WatsonTaskKey.GENERATE_REVENUE_CENTER_FORECAST;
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
}
