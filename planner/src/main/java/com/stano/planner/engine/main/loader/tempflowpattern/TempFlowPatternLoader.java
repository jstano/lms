package com.stano.planner.engine.main.loader.tempflowpattern;

import com.stano.planner.engine.entities.TempFlowPattern;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.repositories.TempFlowPatternDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class TempFlowPatternLoader {

   @Autowired
   protected TempFlowPatternDAO tempFlowPatternDAO;

   public void load(PlannerModel plannerModel) {

      plannerModel.setTempFlowPatternsByKBIId(
         tempFlowPatternDAO.getTempFlowPatternsForKBIIdsAndDateRange(plannerModel.getKBIIds(), plannerModel.getDates()).stream()
                           .collect(Collectors.groupingBy(tfp -> tfp.getKbi().getId(),
                                                          (Collectors.toMap(TempFlowPattern::getDate, TempFlowPattern::getFlowPattern)))));
   }
}
