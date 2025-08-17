package com.stano.planner.engine.workcontent.kbirelated;

import com.stano.planner.engine.entities.Assignment;
import com.stano.planner.engine.entities.AssignmentShift;
import com.stano.planner.engine.entities.AssignmentShiftDetail;
import com.stano.planner.engine.entities.PlannerSettings;
import com.stano.planner.engine.entities.StandardSet;
import com.stano.planner.engine.main.PlannerModel;
import com.stano.planner.engine.workcontent.utlities.AssignmentShiftDetailService;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class KbiRelatedStandardsProcessorForDate {

   @Autowired private AssignmentShiftDetailService assignmentShiftDetailService;
   @Autowired private KbiRelatedStandardsProcessorForShift kbiRelatedStandardsProcessorForShift;

   public void processStandardsForDate(Assignment assignment,
                                       PlannerModel plannerModel,
                                       PlannerSettings plannerSettings,
                                       LocalDate shiftDate,
                                       StandardSet standardSet) {

      for (AssignmentShift shift : plannerModel.getLaborStructure().getShifts(assignment, standardSet)) {
         AssignmentShiftDetail assignmentShiftDetail = assignmentShiftDetailService.getAssignmentShiftDetail(shiftDate, null, plannerModel, shift);

         if (assignmentShiftDetail == null || !assignmentShiftDetail.hasTimes()) {
            continue;
         }

         GeneratorParameters generatorParameters = new GeneratorParameters(plannerModel,
                                                                           assignment,
                                                                           plannerSettings,
                                                                           shiftDate,
                                                                           assignmentShiftDetail);

         kbiRelatedStandardsProcessorForShift.processStandardsForShift(generatorParameters);
      }
   }
}
