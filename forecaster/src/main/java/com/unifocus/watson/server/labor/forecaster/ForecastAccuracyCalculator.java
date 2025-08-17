package com.unifocus.watson.server.labor.forecaster;

import com.unifocus.watson.server.dao.EnvStatDAO;
import com.unifocus.watson.server.dao.KBILaborConfigDAO;
import com.unifocus.watson.server.dao.KBIStatDAO;
import com.unifocus.watson.server.hibernate.entity.EnvStat;
import com.unifocus.watson.server.hibernate.entity.KBI;
import com.unifocus.watson.server.hibernate.entity.KBIStat;
import com.unifocus.watson.server.hibernate.entity.Property;
import org.joda.time.LocalDate;

import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.unifocus.watson.common.enums.KBIType.*;

@Named
public class ForecastAccuracyCalculator extends AbstractForecastAccuracyCalculator {

   private final KBILaborConfigDAO kbiLaborConfigDAO;

   @Inject
   public ForecastAccuracyCalculator(EnvStatDAO envStatDAO,
                                     KBIStatDAO kbiStatDAO,
                                     KBILaborConfigDAO kbiLaborConfigDAO) {

      super(envStatDAO, kbiStatDAO);
      this.kbiLaborConfigDAO = kbiLaborConfigDAO;
   }

   public void calculateForecastAccuracy(LocalDate startDate, Property property) {

      List<Integer> forecastKBIIds = kbiLaborConfigDAO.findAllKBIsForKBISetBasedOnType(property.getForecastKBISetId(), STATISTICAL)
                                                      .stream()
                                                      .map(KBI::getID)
                                                      .collect(Collectors.toList());
      forecastKBIIds.forEach(kbiId -> calculateAccuracyForKBI(startDate, kbiId, property.getID()));
   }

   @Override
   List<KBIStat> getKBIStatsToCalculate(LocalDate startDate, Map<LocalDate, KBIStat> dateToKBIStatMapForKBI) {

      return dateToKBIStatMapForKBI.values().stream()
                                   .filter(stat -> stat.getDate().isOnOrAfter(startDate))
                                   .collect(Collectors.toList());
   }

   @Override
   Map<LocalDate, EnvStat> getDateToEnvStatMapForKBI(int kbiId, LocalDate startDate) {

      return envStatDAO.findEnvStatsForKBIId(kbiId).stream().collect(Collectors.toMap(EnvStat::getDate, Function.identity()));
   }

   @Override
   Map<LocalDate, KBIStat> getDateToKBIStatMapForKBI(int kbiId, LocalDate startDate, int propertyId) {

      return kbiStatDAO.findAllForKBIId(kbiId, propertyId).stream().collect(Collectors.toMap(KBIStat::getDate, Function.identity()));
   }
}
