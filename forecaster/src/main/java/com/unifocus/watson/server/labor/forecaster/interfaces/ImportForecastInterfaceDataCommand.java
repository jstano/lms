package com.unifocus.watson.server.labor.forecaster.interfaces;

import com.unifocus.uniportal.server.command.UniPortalDataAccessCommand;
import com.unifocus.watson.server.command.CommandUtil;
import org.joda.time.LocalDate;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Scope("prototype")
public class ImportForecastInterfaceDataCommand extends UniPortalDataAccessCommand<String> {
   public ImportForecastInterfaceDataCommand(Map<String, Object> params) {

      startDate = new LocalDate(params.get("startDate"));
      endDate = new LocalDate(params.get("endDate"));
   }

   @Override
   public String execute() {

      return CommandUtil.callCommand(ForecastInterfaceDataImportWatsonCommand.class, startDate, endDate);
   }

   private LocalDate startDate;
   private LocalDate endDate;
}
