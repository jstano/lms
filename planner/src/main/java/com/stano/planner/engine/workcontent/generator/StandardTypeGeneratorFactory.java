package com.stano.planner.engine.workcontent.generator;

import com.stano.planner.engine.entities.StandardType;
import com.stano.planner.engine.workcontent.StandardTypeGenerator;
import com.stano.planner.engine.workcontent.kbirelated.KBIRelatedGenerator;
import com.stano.planner.engine.workcontent.none.NoneGenerator;
import com.stano.planner.engine.workcontent.salaried.SalariedGenerator;
import com.stano.planner.engine.workcontent.simplenonflowed.SimpleNonFlowedGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class StandardTypeGeneratorFactory {
   @Autowired private KBIRelatedGenerator kbiRelatedGenerator;
   @Autowired private SalariedGenerator salariedGenerator;
   @Autowired private SimpleNonFlowedGenerator simpleNonFlowedGenerator;

   public StandardTypeGenerator getGenerator(StandardType standardType) {
      return switch (standardType) {
         case KBI_RELATED -> kbiRelatedGenerator;
         case SALARIED -> salariedGenerator;
         case SIMPLE_NON_FLOWED -> simpleNonFlowedGenerator;
         default -> new NoneGenerator();
      };
   }
}
