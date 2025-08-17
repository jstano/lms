package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;
import com.unifocus.tbx.core.TDatePeriod;
import com.unifocus.watson.shared.IWatsonData;
import com.unifocus.watson.shared.data.Property;

import java.util.List;

public class StatisticalKBIAnalyzer {

   /**
    * Create a KBIStatisticalAnalyzer object with the specified related kbis. The
    * relatedKBIList contains StatRelatedKBI objects.
    */
   public StatisticalKBIAnalyzer(KBIReaderWriter kbiReaderWriter, KBIList kbiList, KBI kbi, List statDays) {

      this.kbiReaderWriter = kbiReaderWriter;
      this.kbiList = kbiList;
      this.kbi = kbi;
      this.statDays = statDays;
   }

   /**
    * Perform the statistical analysis for the specified date.
    */
   public Double calculate(TDate date) throws KBIComputeException, DataAccessException, InvalidDateException {

      TDatePeriod datePeriod = kbiReaderWriter.getDates();
      TDatePeriod snapshot = new TDatePeriod(new TDate(datePeriod.getStartDate()), new TDate(datePeriod.getEndDate()));

      int dowIndex = snapshot.getDayOfWeekFromDate(date);
      int absoluteDayIndex = 0;

      try {
         absoluteDayIndex = snapshot.getAbsoluteDayIndex(dowIndex);
      }
      catch (IllegalStateException x) {
         throw new IllegalStateException("getAbsoluteDayIndex returned a negative # ==> KBIID = " + kbi.getId() +
                                         ", KBI Name = " + kbi.getName() +
                                         ", Absolute Day Index = " + absoluteDayIndex +
                                         ", DOW Index = " + dowIndex +
                                         ", Start Date = " + datePeriod.getStartDate() +
                                         ", End Date = " + datePeriod.getEndDate() +
                                         ", Date = " + date +
                                         ", snapshot = " + snapshot,
                                         x);
      }

      StatKBI statKBI = (StatKBI)statDays.get(absoluteDayIndex);

      if (statKBI.getType() == StatKBIType.TAES) {
         StatRelatedKBI relatedKBI = (StatRelatedKBI)statKBI.getRelatedKBIs().get(0);

         TAESAnalyzer analyzer = new TAESAnalyzer(relatedKBI.getKBIID(), kbiReaderWriter, getProperty().getId());

         return analyzer.calculate(date);
      }
      else if (statKBI.getType() == StatKBIType.REGRESSION) {
         RegressionAnalyzer analyzer = new RegressionAnalyzer(kbiReaderWriter, kbiList, kbi, statKBI.getRelatedKBIs());

         return analyzer.calculate(date);
      }

      return null;
   }

   /**
    * Get the attached KBIReaderWriter object.
    */
   public KBIReaderWriter getKBIReaderWriter() {

      return kbiReaderWriter;
   }

   /**
    * Get the attached KBIList object.
    */
   public KBIList getKBIList() {

      return kbiList;
   }

   /**
    * Get the associated watsonData object.
    */
   public IWatsonData getWatsonData() {

      return kbiReaderWriter.getWatsonData();
   }

   /**
    * Get the associated property object.
    */
   public Property getProperty() throws DataAccessException {

      return kbiReaderWriter.getProperty();
   }

   /**
    * Get the kbi that we are performing statistical analysis on.
    */
   public KBI getKBI() {

      return kbi;
   }

   private KBIReaderWriter kbiReaderWriter;
   private KBIList kbiList;
   private KBI kbi;
   private List statDays;
}
