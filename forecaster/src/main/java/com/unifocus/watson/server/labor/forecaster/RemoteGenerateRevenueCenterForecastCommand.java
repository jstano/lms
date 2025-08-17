package com.unifocus.watson.server.labor.forecaster;

import com.unifocus.tbx.core.daterange.ArbitraryDateRange;
import com.unifocus.uniportal.server.command.UniPortalDataAccessCommand;
import com.unifocus.uniportal.server.dao.WatsonDatabaseDAO;
import com.unifocus.watson.server.command.CommandUtil;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

@Component
@Scope("prototype")
public class RemoteGenerateRevenueCenterForecastCommand extends UniPortalDataAccessCommand<String> {
   @Resource
   private WatsonDatabaseDAO watsonDatabaseDAO;

   private LocalDate startDate;
   private LocalDate endDate;

   public RemoteGenerateRevenueCenterForecastCommand(Map<String, String> parameters) {

      startDate = new LocalDate(parameters.get("startDate"));
      endDate = new LocalDate(parameters.get("endDate"));
   }
   @Override
   public String execute() {

      return CommandUtil.callCommand(GenerateRevenueCenterForecastCommand.class,
                                     ArbitraryDateRange.of(startDate, endDate));
   }
}
