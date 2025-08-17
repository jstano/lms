package com.unifocus.watson.server.labor.forecaster.engine;

//This class handles the simple statistical calculations for a sampling of data


public class Stats {

   double minima;
   double maxima;
   double range;
   double sumX;
   double mean;
   double mode;
   double variance;
   double stdDeviation;
   double seaMean;

   public static double intervals[] = {0, 12.706, 4.303, 3.182, 2.776, 2.571, 2.447, 2.365,
                                       2.306, 2.262, 2.228, 2.201, 2.179, 2.160};

   public Stats() {

      minima = 0.0;
      maxima = 0.0;
      range = 0.0;
      sumX = 0.0;
      mean = 0.0;
      mode = 0.0;
      variance = 0.0;
      stdDeviation = 0.0;
      seaMean = 0.0;
   }

   // Calls the functions that determine the statistical values for a sample of data

   public void summarizeStats(RowData sampling) {

      int num = sampling.count;
      double[] data = new double[num];

      for (int i = 0; i < num; i++) {
         data[i] = sampling.dataset[i];
      }

      calculateMode(data, num);
      findMinMax(data, num);
      matMean(data, num);
      matStd(data, num);
      if (num > 0) {
         seaMean = stdDeviation / Math.sqrt(num);
      }
      else {
         seaMean = 0.0;
      }
   }

   // Calculates an interval value given the number of values in a sample

   public double calcInterval(double N) {

      if ((stdDeviation != 0) && (N != 0)) {
         return (intervals[(int)(N - 1)] * (stdDeviation / Math.sqrt(N)));
      }
      else {
         return Double.MAX_VALUE;
      }
   }

   // Determines the mode of the sample of data

   public void calculateMode(double[] data, int num) {

      boolean even = true;
      int half = 0;

      if (num % 2 != 0) {
         even = false;
      }

      sortData(data, num);

      if (even) {
         half = num / 2 - 1;
         mode = (data[half] + data[half + 1]) / 2;
      }
      else {
         half = num / 2;
         mode = data[half];
      }
   }

   // Sorts the dataset from smallest to largest

   public void sortData(double[] data, int num) {

      double curVal = 0.0;
      boolean abort = false;
      int k = 0;

      if (num <= 1) {
         return;
      }

      for (int j = 0; j < num; j++) {
         k = j - 1;
         curVal = data[j];
         abort = false;

         while (!abort && k >= 0) {
            if (curVal < data[k]) {
               data[k + 1] = data[k];
               k = k - 1;
            }
            else {
               abort = true;
            }
         }

         data[k + 1] = curVal;
      }
   }

   // Finds the min amd max values in the sample

   public void findMinMax(double[] data, int num) {

      minima = data[0];
      maxima = data[0];

      for (int i = 1; i < num; i++) {
         if (data[i] < minima) {
            minima = data[i];
         }

         if (data[i] > maxima) {
            maxima = data[i];
         }
      }

      range = maxima - minima;
   }

   // Finds the mean of the sample

   public void matMean(double[] data, int num) {

      sumX = 0.0;

      for (int i = 0; i < num; i++) {
         sumX = sumX + data[i];
      }

      mean = sumX / num;
   }

   // Finds the standard deviation for the sample data

   public void matStd(double[] data, int num) {

      double xSqr = 0.0;

      for (int i = 0; i < num; i++) {
         xSqr = xSqr + (data[i] * data[i]);
      }

      if (num == 1) {
         variance = 0;
      }
      else {
         variance = (xSqr - num * mean * mean) / (num - 1);
      }

      stdDeviation = Math.sqrt(Math.abs(variance));
   }
}
