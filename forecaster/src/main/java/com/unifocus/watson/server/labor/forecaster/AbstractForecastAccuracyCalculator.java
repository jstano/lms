package com.unifocus.watson.server.labor.forecaster;

import com.unifocus.tbx.core.DayOfWeek;
import com.unifocus.watson.server.dao.EnvStatDAO;
import com.unifocus.watson.server.dao.KBIStatDAO;
import com.unifocus.watson.server.hibernate.entity.EnvStat;
import com.unifocus.watson.server.hibernate.entity.Environment;
import com.unifocus.watson.server.hibernate.entity.KBIStat;
import org.joda.time.LocalDate;
import org.joda.time.LocalDateTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.unifocus.tbx.core.TDouble.*;
import static java.util.Comparator.*;
import static org.joda.time.DateTimeZone.*;

abstract class AbstractForecastAccuracyCalculator {

   abstract List<KBIStat> getKBIStatsToCalculate(LocalDate startDate, Map<LocalDate, KBIStat> dateToKBIStatMapForKBI);
   abstract Map<LocalDate, EnvStat> getDateToEnvStatMapForKBI(int kbiId, LocalDate startDate);
   abstract Map<LocalDate, KBIStat> getDateToKBIStatMapForKBI(int kbiId, LocalDate startDate, int propertyId);

   private static final int EXCLUSIVE_DATA_POINTS = 4;
   private static final int INCLUSIVE_DATA_POINTS = 3;
   private static final int PERCENT_MULTIPLIER = 100;

   protected final EnvStatDAO envStatDAO;
   protected final KBIStatDAO kbiStatDAO;

   AbstractForecastAccuracyCalculator(EnvStatDAO envStatDAO, KBIStatDAO kbiStatDAO) {
      this.envStatDAO = envStatDAO;
      this.kbiStatDAO = kbiStatDAO;
   }

   void calculateAccuracyForKBI(LocalDate startDate, int kbiId, int propertyId) {
      Map<LocalDate, EnvStat> dateToEnvStatMapForKBI = getDateToEnvStatMapForKBI(kbiId, startDate);
      Map<LocalDate, KBIStat> dateToKBIStatMapForKBI = getDateToKBIStatMapForKBI(kbiId, startDate, propertyId);
      Map<LocalDate, KBIStat> dateToKBIStatDataPointMap = dateToKBIStatMapForKBI.entrySet().stream()
                                                                                .filter(entry -> entry.getValue().getActValue() != null)
                                                                                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

      List<KBIStat> kbiStatsToCalculate = getKBIStatsToCalculate(startDate, dateToKBIStatMapForKBI);

      kbiStatsToCalculate.forEach(kbiStat ->  {
         setSystemAccuracy(kbiStat, dateToKBIStatDataPointMap, dateToEnvStatMapForKBI);
         setManagerAccuracy(kbiStat, dateToKBIStatDataPointMap, dateToEnvStatMapForKBI);
         kbiStat.setLastDateTimeAccuracyCalculated(new LocalDateTime(UTC));
      });
   }

   private void setSystemAccuracy(KBIStat kbiStat, Map<LocalDate, KBIStat> dateToKBIStatMap, Map<LocalDate, EnvStat> dateToEnvStatMap) {
      List<KBIStat> exclusiveKBIStats = getKBIStatsForCurrentKBIStatSystemCalculation(kbiStat, dateToKBIStatMap, dateToEnvStatMap);
      if (exclusiveKBIStats.isEmpty()) {
         kbiStat.setFstMADExclusive(null);
         kbiStat.setFstMAPEExclusive(null);
      }
      else {
         setSystemExclusiveValues(kbiStat, exclusiveKBIStats);
      }
      setSystemInclusiveAccuracy(kbiStat, exclusiveKBIStats);
   }

   private void setSystemInclusiveAccuracy(KBIStat kbiStat, List<KBIStat> exclusiveKBIStats) {
      if (kbiStat.getActValue() == null) {
         kbiStat.setFstMADInclusive(null);
         kbiStat.setFstMAPEInclusive(null);
      }
      else {
         List<KBIStat> inclusiveKBIStats = exclusiveKBIStats.size() == EXCLUSIVE_DATA_POINTS ? new ArrayList<>(exclusiveKBIStats.subList(0, INCLUSIVE_DATA_POINTS)) :
                                                                                               new ArrayList<>(exclusiveKBIStats);
         inclusiveKBIStats.add(kbiStat);
         setSystemInclusiveValues(kbiStat, inclusiveKBIStats);
      }
   }

   private List<KBIStat> getKBIStatsForCurrentKBIStatSystemCalculation(KBIStat kbiStat,
                                                                       Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                       Map<LocalDate, EnvStat> dateToEnvStatMap) {

      if (hasActualEnvironment(kbiStat.getDate(), dateToEnvStatMap)) {
         return getSystemLocalDatesForEnvironment(kbiStat, dateToEnvStatMap, dateToKBIStatMap).stream().map(dateToKBIStatMap::get).collect(Collectors.toList());
      }
      else {
         return getSystemKBIStatsWithoutEnvironmentMatchingDayOfWeek(kbiStat, dateToKBIStatMap, dateToEnvStatMap);
      }
   }

   private List<LocalDate> getSystemLocalDatesForEnvironment(KBIStat kbiStat,
                                                             Map<LocalDate, EnvStat> dateToEnvStatMap,
                                                             Map<LocalDate, KBIStat> dateToKBIStatMap) {

      Environment actualEnvironment = dateToEnvStatMap.get(kbiStat.getDate()).getActualEnvironment();
      if (actualEnvironment.isIgnoreDOW()) {
         return getSystemLocalDatesIgnoringDayOfWeek(kbiStat, dateToEnvStatMap, dateToKBIStatMap, actualEnvironment);
      }
      else {
         return getSystemLocalDatesComparingDayOfWeek(kbiStat, dateToEnvStatMap, dateToKBIStatMap, actualEnvironment);
      }
   }

   private List<LocalDate> getSystemLocalDatesIgnoringDayOfWeek(KBIStat kbiStat,
                                                                Map<LocalDate, EnvStat> dateToEnvStatMap,
                                                                Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                Environment actualEnvironment) {

      return dateToEnvStatMap.entrySet().stream()
                                        .filter(entry -> entry.getKey().isBefore(kbiStat.getDate()) &&
                                                         hasActualEnvironment(entry.getKey(), dateToEnvStatMap) &&
                                                         entry.getValue().getActualEnvironment().getID() == actualEnvironment.getID() &&
                                                         dateToKBIStatMap.containsKey(entry.getKey()))
                                        .map(Map.Entry::getKey)
                                        .sorted(comparing(LocalDate::new).reversed())
                                        .limit(EXCLUSIVE_DATA_POINTS)
                                        .collect(Collectors.toList());
   }

   private List<LocalDate> getSystemLocalDatesComparingDayOfWeek(KBIStat kbiStat,
                                                                 Map<LocalDate, EnvStat> dateToEnvStatMap,
                                                                 Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                 Environment actualEnvironment) {

      DayOfWeek kbiStatDayOfWeek = DayOfWeek.fromLocalDate(kbiStat.getDate());
      return dateToEnvStatMap.entrySet().stream()
                             .filter(entry -> entry.getKey().isBefore(kbiStat.getDate()) &&
                                              hasActualEnvironment(entry.getKey(), dateToEnvStatMap) &&
                                              DayOfWeek.fromLocalDate(entry.getKey()) == kbiStatDayOfWeek &&
                                              entry.getValue().getActualEnvironment().getID() == actualEnvironment.getID() &&
                                              dateToKBIStatMap.containsKey(entry.getKey()))
                             .map(Map.Entry::getKey)
                             .sorted(comparing(LocalDate::new).reversed())
                             .limit(EXCLUSIVE_DATA_POINTS)
                             .collect(Collectors.toList());
   }

   private List<KBIStat> getSystemKBIStatsWithoutEnvironmentMatchingDayOfWeek(KBIStat kbiStat,
                                                                              Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                              Map<LocalDate, EnvStat> dateToEnvStatMap) {

      LocalDate kbiStatDate = kbiStat.getDate();
      DayOfWeek kbiStatDayOfWeek = DayOfWeek.fromLocalDate(kbiStatDate);
      List<LocalDate> localDates = dateToKBIStatMap.entrySet().stream()
                                                   .filter(entry -> !hasActualEnvironment(entry.getKey(), dateToEnvStatMap) &&
                                                                    DayOfWeek.fromLocalDate(entry.getKey()) == kbiStatDayOfWeek &&
                                                                    entry.getKey().isBefore(kbiStatDate))
                                                   .map(Map.Entry::getKey)
                                                   .sorted(comparing(LocalDate::new).reversed())
                                                   .limit(EXCLUSIVE_DATA_POINTS)
                                                   .collect(Collectors.toList());
      return localDates.stream().map(dateToKBIStatMap::get).collect(Collectors.toList());
   }

   private void setSystemInclusiveValues(KBIStat kbiStat, List<KBIStat> inclusiveKBIStats) {
      int fstMADInclusive = getCalculatedSystemMAD(inclusiveKBIStats);
      kbiStat.setFstMADInclusive(fstMADInclusive);
      int fstMAPEInclusive = round(inclusiveKBIStats.stream()
                                                    .mapToDouble(this::getFstMAPEForKBIStat)
                                                    .average().getAsDouble());
      kbiStat.setFstMAPEInclusive(fstMAPEInclusive);
   }

   private void setSystemExclusiveValues(KBIStat kbiStat, List<KBIStat> exclusiveKBIStats) {
      int fstMADExclusive = getCalculatedSystemMAD(exclusiveKBIStats);
      kbiStat.setFstMADExclusive(fstMADExclusive);
      int fstMAPEExclusive = round(exclusiveKBIStats.stream()
                                                    .mapToDouble(this::getFstMAPEForKBIStat)
                                                    .average().getAsDouble());
      kbiStat.setFstMAPEExclusive(fstMAPEExclusive);
   }

   private int getCalculatedSystemMAD(List<KBIStat> kbiStats) {
      return round((double)kbiStats.stream()
                                        .mapToInt(stat -> Math.abs((stat.getFstValue() == null ? 0 : stat.getFstValue()) - stat.getActValue()))
                                        .sum() / kbiStats.size());
   }

   private double getFstMAPEForKBIStat(KBIStat kbiStat) {
      if (kbiStat.getFstValue() == null || kbiStat.getFstValue() == 0) {
         return kbiStat.getActValue() == 0 ? 0 : PERCENT_MULTIPLIER;
      }
      if (kbiStat.getActValue() == 0) {
         return PERCENT_MULTIPLIER;
      }
      return Math.abs((double)(kbiStat.getFstValue() - kbiStat.getActValue()) / kbiStat.getActValue()) * PERCENT_MULTIPLIER;
   }

   private void setManagerAccuracy(KBIStat kbiStat, Map<LocalDate, KBIStat> dateToKBIStatMap, Map<LocalDate, EnvStat> dateToEnvStatMap) {
      List<KBIStat> exclusiveKBIStats = getKBIStatsForCurrentKBIStatManagerCalculation(kbiStat, dateToKBIStatMap, dateToEnvStatMap);
      if (exclusiveKBIStats.isEmpty()) {
         kbiStat.setAdjMADExclusive(null);
         kbiStat.setAdjMAPEExclusive(null);
      }
      else {
         setManagerExclusiveValues(kbiStat, exclusiveKBIStats);
      }
      if (kbiStat.getActValue() == null) {
         kbiStat.setAdjMADInclusive(null);
         kbiStat.setAdjMAPEInclusive(null);
      }
      else {
         setManagerInclusiveAccuracy(kbiStat, exclusiveKBIStats);
      }
   }

   private void setManagerInclusiveAccuracy(KBIStat kbiStat, List<KBIStat> exclusiveKBIStats) {
      boolean managerOverrode = managerOverrodeForecast(kbiStat);
      List<KBIStat> inclusiveKBIStats = exclusiveKBIStats.size() == EXCLUSIVE_DATA_POINTS && managerOverrode ? new ArrayList<>(exclusiveKBIStats.subList(0, INCLUSIVE_DATA_POINTS)) :
                                                                                                               new ArrayList<>(exclusiveKBIStats);
      if (managerOverrode) {
         inclusiveKBIStats.add(kbiStat);
      }
      if (inclusiveKBIStats.isEmpty()) {
         kbiStat.setAdjMADInclusive(null);
         kbiStat.setAdjMAPEInclusive(null);
      }
      else {
         setManagerInclusiveValues(kbiStat, inclusiveKBIStats);
      }
   }

   private List<KBIStat> getKBIStatsForCurrentKBIStatManagerCalculation(KBIStat kbiStat,
                                                                        Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                        Map<LocalDate, EnvStat> dateToEnvStatMap) {

      if (hasActualEnvironment(kbiStat.getDate(), dateToEnvStatMap)) {
         return getManagerLocalDatesForEnvironment(kbiStat, dateToKBIStatMap, dateToEnvStatMap).stream()
                                                                                               .map(dateToKBIStatMap::get)
                                                                                               .collect(Collectors.toList());
      }
      else {
         return getManagerKBIStatsWithoutEnvironmentMatchingDayOfWeek(kbiStat, dateToKBIStatMap, dateToEnvStatMap);
      }
   }

   private List<LocalDate> getManagerLocalDatesForEnvironment(KBIStat kbiStat,
                                                              Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                              Map<LocalDate, EnvStat> dateToEnvStatMap) {

      Environment actualEnvironment = dateToEnvStatMap.get(kbiStat.getDate()).getActualEnvironment();
      if (actualEnvironment.isIgnoreDOW()) {
         return getManagerLocalDatesIgnoringDayOfWeek(kbiStat, dateToKBIStatMap, dateToEnvStatMap, actualEnvironment);
      }
      else {
         return getManagerLocalDatesComparingDayOfWeek(kbiStat, dateToKBIStatMap, dateToEnvStatMap, actualEnvironment);
      }
   }

   private List<LocalDate> getManagerLocalDatesIgnoringDayOfWeek(KBIStat kbiStat,
                                                                 Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                 Map<LocalDate, EnvStat> dateToEnvStatMap,
                                                                 Environment actualEnvironment) {

      return dateToEnvStatMap.entrySet().stream()
                                        .filter(entry -> entry.getKey().isBefore(kbiStat.getDate()) &&
                                                         hasActualEnvironment(entry.getKey(), dateToEnvStatMap) &&
                                                         entry.getValue().getActualEnvironment().getID() == actualEnvironment.getID() &&
                                                         dateToKBIStatMap.containsKey(entry.getKey()) &&
                                                         managerOverrodeForecast(dateToKBIStatMap.get(entry.getKey())))
                                        .map(Map.Entry::getKey)
                                        .sorted(comparing(LocalDate::new).reversed())
                                        .limit(EXCLUSIVE_DATA_POINTS)
                                        .collect(Collectors.toList());
   }

   private List<LocalDate> getManagerLocalDatesComparingDayOfWeek(KBIStat kbiStat,
                                                                  Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                  Map<LocalDate, EnvStat> dateToEnvStatMap,
                                                                  Environment actualEnvironment) {

      DayOfWeek kbiStatDayOfWeek = DayOfWeek.fromLocalDate(kbiStat.getDate());
      return dateToEnvStatMap.entrySet().stream()
                             .filter(entry -> entry.getKey().isBefore(kbiStat.getDate()) &&
                                              hasActualEnvironment(entry.getKey(), dateToEnvStatMap) &&
                                              DayOfWeek.fromLocalDate(entry.getKey()) == kbiStatDayOfWeek &&
                                              entry.getValue().getActualEnvironment().getID() == actualEnvironment.getID() &&
                                              dateToKBIStatMap.containsKey(entry.getKey()) &&
                                              managerOverrodeForecast(dateToKBIStatMap.get(entry.getKey())))
                             .map(Map.Entry::getKey)
                             .sorted(comparing(LocalDate::new).reversed())
                             .limit(EXCLUSIVE_DATA_POINTS)
                             .collect(Collectors.toList());
   }

   private void setManagerInclusiveValues(KBIStat kbiStat, List<KBIStat> inclusiveKBIStats) {
      int adjMADInclusive = getCalculatedManagerMAD(inclusiveKBIStats);
      kbiStat.setAdjMADInclusive(adjMADInclusive);
      int adjMAPEInclusive = round(inclusiveKBIStats.stream()
                                                    .mapToDouble(this::getAdjMAPEForKBIStat)
                                                    .average().getAsDouble());
      kbiStat.setAdjMAPEInclusive(adjMAPEInclusive);
   }

   private void setManagerExclusiveValues(KBIStat kbiStat, List<KBIStat> exclusiveKBIStats) {
      int adjMADExclusive = getCalculatedManagerMAD(exclusiveKBIStats);
      kbiStat.setAdjMADExclusive(adjMADExclusive);
      int adjMAPEExclusive = round(exclusiveKBIStats.stream()
                                                    .mapToDouble(this::getAdjMAPEForKBIStat)
                                                    .average().getAsDouble());
      kbiStat.setAdjMAPEExclusive(adjMAPEExclusive);
   }

   private int getCalculatedManagerMAD(List<KBIStat> kbiStats) {
      return round((double)kbiStats.stream()
                                        .mapToInt(stat -> Math.abs((stat.getAdjValue() == null ? 0 : stat.getAdjValue()) - stat.getActValue()))
                                        .sum() / kbiStats.size());
   }

   private double getAdjMAPEForKBIStat(KBIStat kbiStat) {
      if (kbiStat.getAdjValue() == null || kbiStat.getAdjValue() == 0) {
         return kbiStat.getActValue() == 0 ? 0 : PERCENT_MULTIPLIER;
      }
      if (kbiStat.getActValue() == 0) {
         return PERCENT_MULTIPLIER;
      }
      return Math.abs((double)(kbiStat.getAdjValue() - kbiStat.getActValue()) / kbiStat.getActValue()) * PERCENT_MULTIPLIER;
   }

   private List<KBIStat> getManagerKBIStatsWithoutEnvironmentMatchingDayOfWeek(KBIStat kbiStat,
                                                                               Map<LocalDate, KBIStat> dateToKBIStatMap,
                                                                               Map<LocalDate, EnvStat> dateToEnvStatMap) {

      LocalDate kbiStatDate = kbiStat.getDate();
      DayOfWeek kbiStatDayOfWeek = DayOfWeek.fromLocalDate(kbiStatDate);
      List<LocalDate> localDates = dateToKBIStatMap.entrySet().stream()
                                                   .filter(entry -> !hasActualEnvironment(entry.getKey(), dateToEnvStatMap) &&
                                                                    managerOverrodeForecast(dateToKBIStatMap.get(entry.getKey())) &&
                                                                    DayOfWeek.fromLocalDate(entry.getKey()) == kbiStatDayOfWeek &&
                                                                    entry.getKey().isBefore(kbiStatDate))
                                                   .map(Map.Entry::getKey)
                                                   .sorted(comparing(LocalDate::new).reversed())
                                                   .limit(EXCLUSIVE_DATA_POINTS)
                                                   .collect(Collectors.toList());
      return localDates.stream().map(dateToKBIStatMap::get).collect(Collectors.toList());
   }

   private boolean managerOverrodeForecast(KBIStat kbiStat) {
      return !Objects.equals(kbiStat.getFstValue(), kbiStat.getAdjValue());
   }

   private boolean hasActualEnvironment(LocalDate date, Map<LocalDate, EnvStat> dateToEnvStatMap) {
      return dateToEnvStatMap.containsKey(date) && dateToEnvStatMap.get(date).getActualEnvironment() != null;
   }
}