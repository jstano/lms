package com.stano.planner.engine.workcontent.utlities;

import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.ShiftRelatedStandard;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.entities.WorkType;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.main.model.LaborStructure;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ShiftRelatedStandardsFilter {

   public List<ShiftRelatedStandard> filterStandardsForNonStaff(GeneratorParameters generatorParameters) {

      return filterStandards(generatorParameters, false);
   }


   public List<ShiftRelatedStandard> filterStandardsForStaff(GeneratorParameters generatorParameters) {

      return filterStandards(generatorParameters, true);
   }

   private List<ShiftRelatedStandard> filterStandards(GeneratorParameters generatorParameters, boolean includeStaffStandards) {

      PlannerModel plannerModel = generatorParameters.getPlannerModel();
      LaborStructure laborStructure = plannerModel.getLaborStructure();

      List<ShiftRelatedStandard> filtered = new ArrayList<ShiftRelatedStandard>();

      for (ShiftRelatedStandard shiftRelatedStandard : laborStructure.getShiftRelatedStandards(generatorParameters.getAssignment(),
                                                                                               generatorParameters.getStandardSet())) {
         if (shouldIncludeStandard(shiftRelatedStandard, generatorParameters.getStandardSet(), generatorParameters.getAssignmentShift())) {
            if (includeStaffStandards && shiftRelatedStandard.getWorkType() == WorkType.STAFF) {
               filtered.add(shiftRelatedStandard);
            }
            else if (!includeStaffStandards && shiftRelatedStandard.getWorkType() != WorkType.STAFF) {
               filtered.add(shiftRelatedStandard);
            }
         }
      }
      return filtered;
   }


   private boolean shouldIncludeStandard(ShiftRelatedStandard shiftRelatedStandard, StandardSet standardSet, AssignmentShift shift) {

      if (shiftRelatedStandard.getStandardSet().getId() != standardSet.getId()) {
         return false;
      }

      if (shiftRelatedStandard.getAssignmentShift().getId() != shift.getId()) {
         return false;
      }

      return true;
   }

}
