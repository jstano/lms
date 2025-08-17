package com.stano.planner.engine.main.loader;

import com.stano.planner.engine.entities.PlannerMode;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.loader.queryapis.ActualsQueryAPI;
import com.stano.planner.engine.main.loader.queryapis.ForecastingQueryAPI;
import com.stano.planner.engine.main.loader.queryapis.LaborStandardsQueryAPI;
import com.stano.planner.engine.main.loader.queryapis.StandardSetDynamicRangeDTO;
import com.stano.planner.engine.main.loader.queryapis.StandardSetDynamicRangesDTO;
import com.stano.planner.engine.repositories.StandardSetDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class StandardSetDynamicDataLoader {
   private final LaborStandardsQueryAPI laborStandardsQueryAPI;
   private final StandardSetDAO standardSetDAO;
   private final ForecastingQueryAPI forecastingQueryAPI;
   private final ActualsQueryAPI actualsQueryAPI;

   @Autowired
   public StandardSetDynamicDataLoader(LaborStandardsQueryAPI laborStandardsQueryAPI,
                                       StandardSetDAO standardSetDAO,
                                       ForecastingQueryAPI forecastingQueryAPI,
                                       ActualsQueryAPI actualsQueryAPI) {
      this.laborStandardsQueryAPI = laborStandardsQueryAPI;
      this.standardSetDAO = standardSetDAO;
      this.forecastingQueryAPI = forecastingQueryAPI;
      this.actualsQueryAPI = actualsQueryAPI;
   }

   public void loadDynamicRanges(PlannerModel plannerModel) {
      StandardSetDynamicRangesDTO standardSetDynamicRanges = laborStandardsQueryAPI.getStandardSetDynamicRanges(plannerModel.getProperty().getId());
      Map<Integer, StandardSet> standardSetsById = buildStandardSetMap(standardSetDynamicRanges);
      Map<LocalDate, Integer> kbiValues = buildKBIValues(plannerModel, standardSetDynamicRanges);

      setStandardSetFromHighestRange(plannerModel, standardSetDynamicRanges, standardSetsById);
      setDynamicStandardSetList(plannerModel, standardSetDynamicRanges, standardSetsById);
      setEffectiveStandardSetByDate(plannerModel, standardSetDynamicRanges, standardSetsById, kbiValues);
      plannerModel.setDynamicStandardSetsKBIValues(kbiValues);
   }

   private Map<Integer, StandardSet> buildStandardSetMap(StandardSetDynamicRangesDTO standardSetDynamicRanges) {
      return standardSetDAO.findByIDs(standardSetDynamicRanges.getStandardSetDynamicRanges()
                                                              .stream()
                                                              .map(StandardSetDynamicRangeDTO::getStandardSetId)
                                                              .distinct()
                                                              .collect(Collectors.toList()))
                           .stream()
                           .collect(Collectors.toMap(StandardSet::getId, Function.identity()));
   }

   private Map<LocalDate, Integer> buildKBIValues(PlannerModel plannerModel, StandardSetDynamicRangesDTO standardSetDynamicRanges) {
      Map<LocalDate, Integer> initialValues = plannerModel.getPlannerMode() == PlannerMode.STANDARD ?
                                              actualsQueryAPI.getActualValueForKBIAndDates(plannerModel.getProperty().getId(),
                                                                                           standardSetDynamicRanges.getStandardSetDynamicRanges()
                                                                                                                   .get(0)
                                                                                                                   .getKbiId(),
                                                                                           plannerModel.getDates().getDates())
                                                                                                    :
                                              forecastingQueryAPI.getManagerValueForKBIAndDates(plannerModel.getProperty().getId(),
                                                                                                standardSetDynamicRanges.getStandardSetDynamicRanges()
                                                                                                                        .get(0)
                                                                                                                        .getKbiId(),
                                                                                                plannerModel.getDates()
                                                                                                            .getDates());
      initialValues.forEach((key, value) -> {
         if (value == null) {
            initialValues.put(key, 0);
         }
      });

      return initialValues;
   }

   private void setEffectiveStandardSetByDate(PlannerModel plannerModel,
                                              StandardSetDynamicRangesDTO standardSetDynamicRanges,
                                              Map<Integer, StandardSet> standardSets,
                                              Map<LocalDate, Integer> kbiValuesByDate) {

      plannerModel.setEffectiveDynamicStandardSets(plannerModel.getDates()
                                                               .getDates()
                                                               .stream()
                                                               .collect(Collectors.toMap(Function.identity(),
                                                                                         date -> getStandardSetToUse(date,
                                                                                                                     standardSetDynamicRanges,
                                                                                                                     standardSets,
                                                                                                                     kbiValuesByDate))));
   }

   private StandardSet getStandardSetToUse(LocalDate date,
                                           StandardSetDynamicRangesDTO standardSetDynamicRanges,
                                           Map<Integer, StandardSet> standardSets,
                                           Map<LocalDate, Integer> kbiValuesByDate) {

      int kbiValue = kbiValuesByDate.getOrDefault(date, 0) != null ? kbiValuesByDate.getOrDefault(date, 0) : 0;
      return standardSets.get(standardSetDynamicRanges.getStandardSetDynamicRanges()
                                                      .stream()
                                                      .filter(range -> kbiValue >= range.getFromValue() &&
                                                                       kbiValue <= range.getToValue())
                                                      .findFirst().get().getStandardSetId());
   }

   private void setStandardSetFromHighestRange(PlannerModel plannerModel,
                                               StandardSetDynamicRangesDTO standardSetDynamicRanges,
                                               Map<Integer, StandardSet> standardSets) {

      plannerModel.setStandardSetOnHighestDynamicRange(standardSets.get(Collections.max(standardSetDynamicRanges.getStandardSetDynamicRanges(),
                                                                                        Comparator.comparing(r -> r.getFromValue()))
                                                                                   .getStandardSetId()));

   }

   private void setDynamicStandardSetList(PlannerModel plannerModel,
                                          StandardSetDynamicRangesDTO standardSetDynamicRanges,
                                          Map<Integer, StandardSet> standardSets) {

      plannerModel.setDynamicStandardSets(standardSetDynamicRanges.getStandardSetDynamicRanges()
                                                                  .stream()
                                                                  .map(r -> standardSets.get(r.getStandardSetId()))
                                                                  .collect(Collectors.toList()));
   }
}
