package com.stano.planner.engine.workcontent.simplenonflowed;

import com.stano.planner.engine.entities.WorkContent;
import com.stano.planner.engine.workcontent.calculator.WorkContentCalculator;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;


@Component
public class SimpleNonFlowedWorkContentCreator {

   public List<WorkContent> createWorkContentFromShifts(SimpleNonFlowedCalculationResult simpleNonFlowedCalculationResult,
                                                        GeneratorParameters generatorParameters) {

      return generateWorkContentRecords(simpleNonFlowedCalculationResult, generatorParameters);
   }

   public List<WorkContent> generateWorkContentRecords(SimpleNonFlowedCalculationResult simpleNonFlowedCalculationResult,
                                                       GeneratorParameters generatorParameters) {

      WorkContentCalculator workContentCalculator = new WorkContentCalculator(simpleNonFlowedCalculationResult, generatorParameters);

      List<WorkContent> workContents = new ArrayList<WorkContent>();

      int halfNumberOfFullShifts = workContentCalculator.getNumberOfFullShifts() / 2;

      for (int shiftCount = 0; shiftCount < halfNumberOfFullShifts; shiftCount++) {
         workContents.addAll(createWorkContentAtStartOfShift(generatorParameters, workContentCalculator));

         workContents.addAll(createWorkContentAtEndOfShift(generatorParameters, workContentCalculator));
      }

      if (hasLeftoverFullShifts(workContentCalculator)) {
         workContents.addAll(createWorkContentAtStartOfShift(generatorParameters, workContentCalculator));
      }

      if (hasLeftoverWork(workContentCalculator)) {
         workContents.addAll(createShortWorkContentRecord(generatorParameters, workContentCalculator));
      }

      return workContents;
   }

   private boolean hasLeftoverFullShifts(WorkContentCalculator workContentCalculator) {

      return workContentCalculator.getNumberOfFullShifts() % 2 != 0;
   }

   private boolean hasLeftoverWork(WorkContentCalculator workContentCalculator) {

      return workContentCalculator.getRemainingWorkHours() != 0;
   }

   private Collection<WorkContent> createWorkContentAtEndOfShift(GeneratorParameters generatorParameters,
                                                                 WorkContentCalculator workContentCalculator) {

      return WorkContentCreatorUtility.createFixedWorkContentRecord(generatorParameters.getPlannerModel().getPlanTypes(),
                                                                    generatorParameters.getAssignment(),
                                                                    generatorParameters.getShiftDate(),
                                                                    workContentCalculator.calculateFullShiftWorkDateTimeRangeForEndOfShift());
   }

   private Collection<WorkContent> createWorkContentAtStartOfShift(GeneratorParameters generatorParameters,
                                                                   WorkContentCalculator workContentCalculator) {

      return WorkContentCreatorUtility.createFixedWorkContentRecord(generatorParameters.getPlannerModel().getPlanTypes(),
                                                                    generatorParameters.getAssignment(),
                                                                    generatorParameters.getShiftDate(),
                                                                    workContentCalculator.calculateFullShiftWorkDateTimeRangeForStartOfShift());
   }

   private Collection<WorkContent> createShortWorkContentRecord(GeneratorParameters generatorParameters,
                                                                WorkContentCalculator workContentCalculator) {

      return WorkContentCreatorUtility.createFixedWorkContentRecord(generatorParameters.getPlannerModel().getPlanTypes(),
                                                                    generatorParameters.getAssignment(),
                                                                    generatorParameters.getShiftDate(),
                                                                    workContentCalculator.calculateRemainingWorkDateTimeRange());
   }
}
