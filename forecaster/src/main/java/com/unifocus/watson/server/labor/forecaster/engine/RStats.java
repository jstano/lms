package com.unifocus.watson.server.labor.forecaster.engine;

// This class handles the more complex statistical analysis of a sampling of data

public class RStats {

   double estStandError;
   double rSqrValue;
   double rValue;
   double regError;
   double dw;

   int numObs;
   int numCol;

   double[] regmat;
   double[] aryinv;
   double[] arya;
   double[] aryg;

   public RStats() {

      estStandError = 0.0;
      rSqrValue = 0.0;
      rValue = 0.0;
      regError = 0.0;
      dw = 0.0;
   }

   public void multiRegress(double[] independents, RowData dependents, int numInd, int numObjects,
                            double[] coefficients, double[] yEstimates, double[] residuals, double[] coefStandError) {

      numObs = numObjects;
      numCol = numInd + 1;

      double regdet = 0.0;

      regmat = new double[numCol * numObs];
      aryinv = new double[numCol * numCol];

      // Basically spread the values of independents array based on the # of independents and places a 1.0 values
      // between sets of independent values.

      for (int i = 0; i < numObs; i++) {
         for (int j = 0; j < numInd; j++) {
            regmat[i * numCol + j + 1] = independents[i * numInd + j];
         }
         regmat[i * numCol] = 1.0;
      }

      arya = matTxTiX(regmat);
      aryg = matYTiX(dependents, regmat);
      regdet = gaussJordan(arya, aryg, coefficients, aryinv);

      resAnalysis(regmat, dependents, coefficients, aryinv, yEstimates, residuals, coefStandError);

      if (regdet < 1.0E-7) {
         regError = 1;
      }
      else {
         regError = 0;
      }
   }

   // This provides an array the has a total count, the total of the elements (two the same), and totals of the elements squared
   // A psuedo matrix reflecting the x matrix from the independents arrays

   public double[] matTxTiX(double[] aryin) {

      double[] aryout = new double[numCol * numCol];

      for (int i = 0; i < numCol; i++) {
         for (int j = 0; j < numCol; j++) {
            aryout[i * numCol + j] = 0.0;

            for (int k = 0; k < numObs; k++) {
               aryout[i * numCol + j] += aryin[k * numCol + j] * aryin[k * numCol + i];
            }
         }
      }
      return aryout;
   }

   // The psuedo matrix of y data

   public double[] matYTiX(RowData aryy, double[] aryx) {

      double[] aryout = new double[numCol];

      for (int i = 0; i < numCol; i++) {
         aryout[i] = 0.0;

         for (int j = 0; j < numObs; j++) {
            aryout[i] += aryy.dataset[j] * aryx[j * numCol + i];
         }
      }

      return aryout;
   }

   // Artificial x(coefary) and y(constary) matrices to simulate this algorithm produces an array of
   // coefficients for the dependent and independents arrays

   public double gaussJordan(double[] coefary, double[] constary, double[] coefficients, double[] invary) {

      int[][] pivList = new int[numCol][2];
      boolean[] pivCheck = new boolean[numCol];

      int row = 0;
      int col = 0;

      double value = 0.0;
      double piv = 0.0;
      double t = 0.0;
      double temp = 0.0;

      double det = 1.0;

      for (int i = 0; i < numCol; i++) {
         pivCheck[i] = false;

         for (int j = 0; j < numCol; j++) {
            invary[i * numCol + j] = coefary[i * numCol + j];     // copy data from the x matrix into invary
         }
      }

      for (int i = 0; i < numCol; i++) {
         value = 0.0;

         for (int j = 0; j < numCol; j++) {
            if (!pivCheck[j]) {
               for (int k = 0; k < numCol; k++) {
                  if (!pivCheck[k]) {
                     //This finds the highest value (NOT the first nonzero value in the row as in Gauss Jordan algorithm)

                     if (Math.abs(invary[j * numCol + k]) > value) {
                        row = j;
                        col = k;
                        value = Math.abs(invary[j * numCol + k]);
                     }
                  }
               }
            }
         }
         pivCheck[col] = true;
         pivList[i][0] = row;
         pivList[i][1] = col;

         // My guess is that the this will maintain the diagonal left pattern needed for the
         // pivot points in the Guass Jordan algorithm. Negative det value to flip the axis.
         // Swaps the values to maintain the col = row alignment.

         if (row != col) {
            det = -det;

            for (int l = 0; l < numCol; l++) {
               temp = invary[row * numCol + 1];
               invary[row * numCol + l] = invary[col * numCol + l];
               invary[col * numCol + l] = temp;
            }
            temp = constary[row];
            constary[row] = constary[col];
            constary[col] = temp;
         }

         piv = invary[col * numCol + col];
         det = det * piv;

         if (det > 1.0E+20) {
            det = 1.0;
         }

         // turn the pivots into a 1 by dividing all the values in its row by the value of the pivot

         invary[col * numCol + col] = 1.0;

         for (int l = 0; l < numCol; l++) {
            invary[col * numCol + l] = invary[col * numCol + l] / piv;
         }

         constary[col] = constary[col] / piv;

         for (int m = 0; m < numCol; m++) {
            if (m != col) {
               t = invary[m * numCol + col];
               invary[m * numCol + col] = 0.0;

               for (int n = 0; n < numCol; n++) {
                  invary[m * numCol + n] = invary[m * numCol + n] - invary[col * numCol + n] * t;
               }
               constary[m] = constary[m] - constary[col] * t;
            }
         }
      }

      for (int i = 0; i < numCol; i++) {
         int m = numCol - i - 1;

         if (pivList[m][0] != pivList[m][1]) {
            row = pivList[m][0];
            col = pivList[m][1];

            for (int j = 0; j < numCol; j++) {
               temp = invary[j * numCol + row];
               invary[j * numCol + row] = invary[j * numCol + col];
               invary[j * numCol + col] = temp;
            }
         }
      }

      for (int i = 0; i < numCol; i++) {
         coefficients[i] = constary[i];
      }

      return det;
   }


   public void resAnalysis(double[] regmat, RowData ymat, double[] regcoef, double[] aryinv,
                           double[] yest, double[] residuals, double[] coefsig) {

      double sumressq = 0.0;
      double sumy = 0.0;
      double sumysqr = 0.0;

      int nxx = 0;

      for (int i = 0; i < numObs; i++) {
         yest[i] = 0.0;

         for (int j = 0; j < numCol; j++) {
            yest[i] += regcoef[j] * regmat[i * numCol + j];
         }

         residuals[i] = yest[i] - ymat.dataset[i];
         sumressq += residuals[i] * residuals[i];
         sumy += ymat.dataset[i];
         sumysqr += ymat.dataset[i] * ymat.dataset[i];
      }

      if (numObs == numCol) {
         nxx = 1;
      }
      else {
         nxx = numObs - numCol;
      }

      rValue = 0.0;

      if (sumressq / nxx < 0.0) {
         rSqrValue = -5.0;
         return;
      }

      estStandError = Math.sqrt(sumressq / nxx);

      for (int i = 0; i < numCol; i++) {
         if (aryinv[i * numCol + i] < 0.0) {
            rSqrValue = -6.0;
            return;
         }
         coefsig[i] = estStandError * Math.sqrt(aryinv[i * numCol + i]);
      }

      if (sumysqr == sumy * sumy) {
         rSqrValue = -7.0;
         return;
      }

      if (sumysqr == (sumy * sumy) / numObs) {
         rSqrValue = -7.0;
         return;
      }

      rSqrValue = 1.0 - sumressq / (sumysqr - (sumy * sumy) / numObs);

      if (rSqrValue < 0.0) {
         rSqrValue = -8.0;
         return;
      }

      rValue = Math.sqrt(rSqrValue);
   }

   // Testing for serial correlations in the least squares regression
   // A lot of code is commented out because it serves no purpose

   public int durbin(RowData resids) {

      double esq1 = 0.0;
      //double esq2    = 0.0;
      double e = 0.0;
      double d = 0.0;
      double r = 0.0;
      double ediff = 0.0;
      //double ediffsm = 0.0;
      double ediffsq = 0.0;

      int obs = numObs;
      int inds = numCol - 1;

      for (int i = obs - 1; i >= 0; i--) {
         if (i == obs - 1) {
            esq1 += resids.dataset[i] * resids.dataset[i];
         }
         else {
            ediff = resids.dataset[i + 1] - resids.dataset[i];
            //esq2 += resids.dataset[i + 1] * resids.dataset[i + 1];
            esq1 += resids.dataset[i] * resids.dataset[i];
            ediffsq += ediff * ediff;
            //ediffsm -= ediff;
         }
      }

      d = ediffsq / esq1;
      //r = ediffsm / esq2;                            // both lines in original code
      r = 1.0 - d / 2;                                // this line cancels the other

      obs -= 1.0;

      e = 1.08 - (inds * 0.13) + ((obs - 15.0) * (0.025 + (inds * 0.008)));
      dw = r;

      if ((d < e) || (d > (4.0 - e))) {
         return 1;
      }

      return 0;
   }
}
