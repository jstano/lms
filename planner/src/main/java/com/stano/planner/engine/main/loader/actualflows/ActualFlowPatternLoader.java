package com.stano.planner.engine.main.loader.actualflows;

import com.stano.planner.engine.entities.FlowPattern;
import com.stano.planner.engine.entities.FlowPatternActual;
import com.stano.planner.engine.entities.FlowPatternPeriod;
import com.stano.planner.engine.entities.Property;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.ActualFlowPatterns;
import com.stano.planner.engine.repositories.FlowPatternActualDAO;
import com.unifocus.framework.numbers.Numbers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static java.util.stream.Collectors.*;

@Component
public class ActualFlowPatternLoader {

   private static final double PERCENTAGE_CONVERSION = 100.0;

   @Autowired
   private FlowPatternActualDAO flowPatternActualDAO;

   public void load(PlannerModel plannerModel) {

      Property property = plannerModel.getProperty();

      List<FlowPatternActual> flowPatternActuals = flowPatternActualDAO.findAllForPropertyAndDateRange(property, plannerModel.getDates());
      plannerModel.setActualFlowPatterns(new ActualFlowPatterns(flowPatternActuals.stream()
                                                                                  .collect(groupingBy(fpa -> fpa.getFlowPattern().getId(),
                                                                                                      groupingBy(FlowPatternActual::getStatDate,
                                                                                                                 collectingAndThen(toList(),
                                                                                                                                   this::convertActualsToFlowPattern))))));
   }

   private FlowPattern convertActualsToFlowPattern(List<FlowPatternActual> actuals) {
      int totalActuals = actuals.stream().filter(actual -> actual.getActualValue() != null).mapToInt(FlowPatternActual::getActualValue).sum();
      FlowPattern flowPattern= new FlowPattern();
      flowPattern.setProperty(actuals.get(0).getFlowPattern().getProperty());
      flowPattern.setName((actuals.get(0).getFlowPattern().getName()));
      flowPattern.setTotalUnits(totalActuals);
      flowPattern.replaceAllFlowPatternPeriods(convertActualsToFlowPatternPeriods(flowPattern, actuals));
      flowPattern.setTotalPercent(Numbers.roundPercent(flowPattern.getFlowPatternPeriod().stream().mapToDouble(FlowPatternPeriod::getPatternValue).sum()));

      return flowPattern;
   }

   private List<FlowPatternPeriod> convertActualsToFlowPatternPeriods(FlowPattern flowPattern, List<FlowPatternActual> actuals) {

      List<FlowPatternPeriod> flowPatternPeriods = new ArrayList<>();
      actuals.forEach(actual -> flowPatternPeriods.add(createNewFlowPattern(flowPattern, actual)));
      return flowPatternPeriods;
   }

   private FlowPatternPeriod createNewFlowPattern(FlowPattern flowPattern, FlowPatternActual actual) {

      FlowPatternPeriod flowPatternPeriod = new FlowPatternPeriod();
      flowPatternPeriod.setFlowPattern(flowPattern);
      flowPatternPeriod.setPatternValue(actual.getActualValue() == null ? 0 : (double)actual.getActualValue() / flowPattern.getTotalUnits() * PERCENTAGE_CONVERSION);
      flowPatternPeriod.setActualValue(actual.getActualValue());
      flowPatternPeriod.setPeriodNo(actual.getPeriodNo());

      return flowPatternPeriod;
   }
}
