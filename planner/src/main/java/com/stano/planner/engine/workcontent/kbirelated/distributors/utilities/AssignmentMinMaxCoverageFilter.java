package com.stano.planner.engine.workcontent.kbirelated.distributors.utilities;

import com.stano.planner.engine.entities.AssignmentMinMaxCoverage;
import com.stano.planner.engine.entities.Environment;
import com.stano.planner.engine.entities.PlannerArraySizeConstants;
import com.stano.planner.engine.workcontent.utlities.GeneratorParameters;
import com.stano.planner.util.TIntPair;
import com.unifocus.framework.daterange.ArbitraryDateRange;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AssignmentMinMaxCoverageFilter {

   public List<TIntPair> getMinMaxCoverage(final GeneratorParameters generatorParameters) {

      List<TIntPair> twoDaysStaffValues = new ArrayList<TIntPair>(PlannerArraySizeConstants.TWODAYSOF5);

      for (LocalDate localDate : ArbitraryDateRange.of(generatorParameters.getShiftDate(), generatorParameters.getShiftDate().plusDays(1))) {
         final Environment environment = generatorParameters.getPlannerModel()
                                                            .getEnvironments()
                                                            .getEnvironmentForDate(localDate);

         Optional<AssignmentMinMaxCoverage> minMaxCoverage = generatorParameters.getAssignment()
                            .getAssignmentMinMaxCoverages()
            .stream()
            .filter(it -> it.getStandardSet().getId() == generatorParameters.getStandardSet().getId() &&
                   it.getEnvironment().getId() == environment.getId())
            .findFirst();

         if (minMaxCoverage != null) {
            twoDaysStaffValues.addAll(minMaxCoverage.get().getStaffValues());
         }
         else {
            for (int aa = 0; aa < PlannerArraySizeConstants.ONEDAYSOF5; aa++) {
               twoDaysStaffValues.add(new TIntPair(0, 0));
            }
         }
      }

      return twoDaysStaffValues;
   }
}
