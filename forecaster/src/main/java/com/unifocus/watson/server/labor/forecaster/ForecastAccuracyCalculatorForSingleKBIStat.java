package com.unifocus.watson.server.labor.forecaster;

import com.unifocus.watson.server.dao.EnvStatDAO;
import com.unifocus.watson.server.dao.KBIStatDAO;
import com.unifocus.watson.server.hibernate.entity.EnvStat;
import com.unifocus.watson.server.hibernate.entity.KBIStat;
import org.joda.time.LocalDate;

import javax.inject.Inject;
import javax.inject.Named;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Named
public class ForecastAccuracyCalculatorForSingleKBIStat extends AbstractForecastAccuracyCalculator {

   @Inject
   public ForecastAccuracyCalculatorForSingleKBIStat(EnvStatDAO envStatDAO, KBIStatDAO kbiStatDAO) {

      super(envStatDAO, kbiStatDAO);
   }

   public void calculateForecastAccuracy(LocalDate editDate, int kbiId, int propertyId) {

      if (kbiStatDAO.findByKBIIdAndDate(kbiId, editDate, propertyId) != null) {
         calculateAccuracyForKBI(editDate, kbiId, propertyId);
      }
   }

   @Override
   List<KBIStat> getKBIStatsToCalculate(LocalDate startDate, Map<LocalDate, KBIStat> dateToKBIStatMapForKBI) {

      return Collections.singletonList(dateToKBIStatMapForKBI.get(startDate));
   }

   @Override
   Map<LocalDate, EnvStat> getDateToEnvStatMapForKBI(int kbiId, LocalDate startDate) {

      return envStatDAO.findEnvStatsForKBIIdOnOrBeforeDate(kbiId, startDate).stream().collect(Collectors.toMap(EnvStat::getDate, Function.identity()));
   }

   @Override
   Map<LocalDate, KBIStat> getDateToKBIStatMapForKBI(int kbiId, LocalDate startDate, int propertyId) {

      return kbiStatDAO.findAllForKBIIdOnOrBeforeDate(kbiId, startDate, propertyId).stream().collect(Collectors.toMap(KBIStat::getDate, Function.identity()));
   }
}
