package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.TDate;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.unifocus.tbx.core.TDouble.*;

public class TAESCalculator {

   private final List<Integer> actuals;
   private final KBIReaderWriter kbiReaderWriter;
   private final int kbiId;
   private final TDate statDate;

   private final List<DataPoint> dataPoints;

   private double alpha; //forecast smoothing component
   private double beta;  // trend adjustment component
   private double mad;  // mean absolute deviation

   public TAESCalculator(List<Integer> actuals,
                         KBIReaderWriter kbiReaderWriter,
                         int kbiId,
                         TDate statDate) {

      this.actuals = actuals;
      this.kbiReaderWriter = kbiReaderWriter;
      this.kbiId = kbiId;
      this.statDate = statDate;

      this.dataPoints = actuals.stream().map(actual -> new DataPoint(actual)).collect(Collectors.toList());
   }

   public TAESResult calculate() {

      findAlphaAndBeta();
      calculateDataPoints(alpha, beta);
      TAESResult result = calculateFinalForecast();
      if (result.getForecast() < 0 || ((LaborKBIReaderWriter)kbiReaderWriter).shouldLogTAESCalculation()) {
         logCalculation(result.getForecast(), result.getTrend());
      }
      return result.getForecast() >= 0 ? result : null;
   }

   private void findAlphaAndBeta() {
      mad = Double.MAX_VALUE;
      IntStream.rangeClosed(0, 100).forEach(alpha -> {
         IntStream.rangeClosed(0, 100).forEach(beta -> {
            calculateDataPoints(alpha / 100.0, beta / 100.0);
            double thisMAD = calculateMAD();
            if (thisMAD < mad) {
               mad = thisMAD;
               this.alpha = round(alpha /100.0, 2);
               this.beta = round(beta / 100.0, 2);
            }
         });
      });
   }

   private void calculateDataPoints(double alpha, double beta) {

      setDataPointValuesForInitialDataPoint(dataPoints.get(dataPoints.size()-1));
      for (int i = dataPoints.size()-2; i >= 0; i--) {
         setDataPointValuesForDataPoint(dataPoints.get(i + 1), dataPoints.get(i), alpha, beta);
      }
   }

   private TAESResult calculateFinalForecast() {
      DataPoint finalDP = new DataPoint(0);
      setDataPointValuesForDataPoint(dataPoints.get(0), finalDP, alpha, beta);
      return new TAESResult(finalDP.finalForecast(), finalDP.trend);
   }

   private double calculateMAD() {

      return round(dataPoints.stream().mapToDouble(DataPoint::absDeviation).sum() / (double)(dataPoints.size() - 1),4);
   }

   private void setDataPointValuesForInitialDataPoint(DataPoint dp) {

      dp.initialForecast = dp.actual;
      dp.trend = 0;
   }

   private void setDataPointValuesForDataPoint(DataPoint previousDP, DataPoint currentDP, double alpha, double beta) {

      currentDP.initialForecast = round(previousDP.finalForecast() + alpha * (previousDP.actual - previousDP.finalForecast()));
      currentDP.trend = round(previousDP.trend + beta * (currentDP.initialForecast - previousDP.finalForecast()));
   }

   private void logCalculation(int result, int trend) {

      String calculationData = "Data Points: " + actuals.toString() +
                               ", Alpha: " + alpha +
                               ", Beta: " + beta +
                               ", MAD: " + mad +
                               ", Forecast: " + result +
                               ", Trend: " + trend;

      ((LaborKBIReaderWriter)kbiReaderWriter).insertTAESCalculationLog(kbiId, statDate, calculationData);
   }


   private class DataPoint {

      public int actual;
      public int initialForecast;
      public int trend;

      private DataPoint(int actual) {

         this.actual = actual;
      }

      public int finalForecast() {

         return initialForecast + trend;
      }

      public int absDeviation() {

         return Math.abs(actual - finalForecast());
      }
   }
}


