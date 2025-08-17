package com.unifocus.watson.server.labor.forecaster;

import com.unifocus.watson.common.enums.WatsonTaskKey;
import com.unifocus.watson.server.command.WatsonTaskDataAccessCommand;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class CalculateForecastAccuracyCommand extends WatsonTaskDataAccessCommand {

   @Autowired
   private ForecastAccuracyCalculator forecastAccuracyCalculator;

   private final LocalDate startDate;
   private final int propertyId;

   public CalculateForecastAccuracyCommand(LocalDate startDate, int propertyId) {
      this.startDate = startDate;
      this.propertyId = propertyId;
   }

   @Override
   public Void execute() {
      forecastAccuracyCalculator.calculateForecastAccuracy(startDate, propertyDAO.findByID(propertyId));
      return null;
   }

   @Override
   public WatsonTaskKey getWatsonTaskKey() {
      return WatsonTaskKey.FORECAST_ACCURACY_CALCULATED;
   }

   @Override
   public String getWatsonTaskNotes(){
      return "Start Date: " + startDate;
   }

   @Override
   public LocalDate getWatsonTaskReferenceDate() {
      return new LocalDate();
   }
}
