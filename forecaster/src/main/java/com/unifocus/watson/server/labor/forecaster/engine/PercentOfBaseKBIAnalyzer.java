package com.unifocus.watson.server.labor.forecaster.engine;

import com.unifocus.tbx.core.DataAccessException;
import com.unifocus.tbx.core.TDate;

import java.util.List;

public class PercentOfBaseKBIAnalyzer {

   private static final KBIStatType DEFAULT_KBISTATTYPE_FOR_BUDGETKBIREADERWRITER = KBIStatType.FORECASTED;

   public PercentOfBaseKBIAnalyzer(KBIReaderWriter kbiReaderWriter, KBI kbi, List percents, KBI baseKBI) {

      this.kbiReaderWriter = kbiReaderWriter;
      this.kbi = kbi;
      this.baseKBI = baseKBI;
      this.percents = percents;
      computing = false;
   }

   public KBI getKBI() {

      return kbi;
   }

   public KBI getBaseKBI() {

      return baseKBI;
   }

   public KBIPercent getPercents(int periodNo) {

      return (KBIPercent)percents.get(periodNo);
   }

   public Double computeValue(TDate date, int periodNo) throws KBIComputeException, DataAccessException, InvalidDateException {

      Double value = new Double(0.0);

      if (baseKBI != null) {
         if (baseKBI.getId() != kbi.getId()) {

            if (computing) {
               throw new KBIComputeException(kbi.getCode(),"Recursive Error");
            }

            computing = true;
            KBIPercent percents = getPercents(periodNo);

            //the dayOfWeek returns 1-7 Sun - Sat, so subtract 1 for percents indexing
            int dayOfWeek = date.dayOfWeek() - 1;
            double dayOfWeekPercent = percents.getPercent(dayOfWeek) / 100.0;
            Double dayValue = null;

            if (kbiReaderWriter instanceof LaborKBIReaderWriter) {
               LaborKBIReaderWriter laborKBIReaderWriter = (LaborKBIReaderWriter)kbiReaderWriter;

               Double overrideValue = laborKBIReaderWriter.readKBIOverrideValue(baseKBI, date);

               if (overrideValue != null) {
                  dayValue = overrideValue;
               }
               else {
                  dayValue = kbiReaderWriter.readKBIValue(baseKBI, date, null);
               }
            }
            else {
               dayValue = baseKBI.computeValue(date, DEFAULT_KBISTATTYPE_FOR_BUDGETKBIREADERWRITER);
            }

            if (dayValue != null) {
               value = dayValue * dayOfWeekPercent;
            }

            computing = false;
         }
         else {
            throw new KBIComputeException(kbi.getCode(), "The Base KBI cannot be the same as the Percent Of Base KBI itself.");
         }
      }
      return value;
   }

   private final KBIReaderWriter kbiReaderWriter;
   private final KBI kbi;
   private final KBI baseKBI;
   private final List percents;
   private boolean computing;
}
