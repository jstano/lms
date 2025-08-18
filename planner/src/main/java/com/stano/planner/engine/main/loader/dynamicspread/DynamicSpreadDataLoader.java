package com.stano.planner.engine.main.loader.dynamicspread;

import com.stano.planner.engine.entities.DynamicSpreadValue;
import com.stano.planner.engine.entities.KBI;
import com.stano.planner.engine.entities.KbiId;
import com.stano.planner.engine.entities.PeriodLength;
import com.stano.planner.engine.entities.ValueType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.DynamicSpreadValueDAO;
import com.stano.planner.engine.workcontent.utlities.DynamicSpreadProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Component
public class DynamicSpreadDataLoader {

   @Autowired
   private DynamicSpreadValueDAO dynamicSpreadValueDAO;

   public DynamicSpreadProvider load(PlannerModel plannerModel) {

      List<KBI> kbis = plannerModel.getForecastStructure().getKbis();

      return new DynamicSpreadProvider(populateDynamicSpreadData(getDynamicSpreadData(kbis, plannerModel)));
   }

   private List<DynamicSpreadValue> getDynamicSpreadData(List<KBI> kbiList, PlannerModel plannerModel) {

      List<KbiId> kbiIds = kbiList.stream().map(KBI::id).collect(Collectors.toList());

      return dynamicSpreadValueDAO.findByKBIIdsAndDateRangeAndType(kbiIds, plannerModel.getDates(), getValueType(plannerModel));
   }

   private Map<KbiId, Map<LocalDate, List<Integer>>> populateDynamicSpreadData(List<DynamicSpreadValue> dynamicSpreadValues) {

      return dynamicSpreadValues.stream()
                                .collect(Collectors.groupingBy(dsv -> dsv.getKbi().id(),
                                                               Collectors.groupingBy(DynamicSpreadValue::getStatDate,
                                                                                     Collectors.collectingAndThen(Collectors.toList(),
                                                                                                                  this::convertDynamicSpreadsToPeriodList))));

   }

   private List<Integer> convertDynamicSpreadsToPeriodList(List<DynamicSpreadValue> dynamicSpreadValues) {

      List<Integer> periodValues = IntStream.range(0, PeriodLength.FIVE.getPeriodsPerDay())
                                            .mapToObj(i -> 0)
                                            .collect(Collectors.toList());

      dynamicSpreadValues.forEach(dynamicSpreadValue -> periodValues.set(dynamicSpreadValue.getPeriodNo(), dynamicSpreadValue.getValue()));
      return periodValues;
   }

   private ValueType getValueType(PlannerModel plannerModel) {

      switch (plannerModel.getPlannerMode()) {
         case PROJECTED:
         case PROJECTED_FORECAST_ONLY:
         case RE_PROJECT:
            return ValueType.FORECAST;
         default:
            return ValueType.ACTUALS;
      }
   }
}
